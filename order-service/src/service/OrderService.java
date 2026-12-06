package service;

import dto.*;
import entity.*;
import exception.BusinessException;
import repository.*;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.*;
import java.util.*;

@Service
public class OrderService {

    private static final List<OrderStatus> UNPAID_STATUSES = List.of(OrderStatus.PENDING_PAYMENT, OrderStatus.PAYMENT_PROCESSING);
    private static final List<OrderStatus> PAID_STATUSES = List.of(
            OrderStatus.AWAITING_DELIVERY, OrderStatus.IN_DELIVERY, OrderStatus.DELIVERED, OrderStatus.COMPLETED
    );
    private static final int TOP_GAMES_LIMIT = 5;
    private static final int MONEY_SCALE = 2;

    private final OrderRepository orderRepository;
    private final CartRepository cartRepository;
    private final DiscountRepository discountRepository;
    private final CatalogLookup catalogLookup;
    private final InventoryOps inventoryOperations;
    private final long expiryMinutes;

    public OrderService(OrderRepository orderRepository,
                        CartRepository cartRepository,
                        DiscountRepository discountRepository,
                        CatalogLookup catalogLookup,
                        InventoryOps inventoryOperations,
                        @Value("${order.expiry-minutes}") long expiryMinutes) {
        this.orderRepository = orderRepository;
        this.cartRepository = cartRepository;
        this.discountRepository = discountRepository;
        this.catalogLookup = catalogLookup;
        this.inventoryOperations = inventoryOperations;
        this.expiryMinutes = expiryMinutes;
    }

    @Transactional
    public OrderResponse createOrder(Long customerId, CheckoutRequest request) {
        Cart cart = cartRepository.findByCustomerId(customerId)
                .orElseThrow(() -> new BusinessException(HttpStatus.BAD_REQUEST, "Cart is empty"));
        if (cart.getItems().isEmpty()) {
            throw new BusinessException(HttpStatus.BAD_REQUEST, "Cart is empty");
        }

        Order order = new Order(customerId);
        List<ReserveRequest.Line> reservationLines = new ArrayList<>();
        for (CartItem cartItem : cart.getItems()) {
            OptionInfo option = catalogLookup.option(cartItem.getProductOptionId());
            if (!option.active()) {
                throw new BusinessException(HttpStatus.CONFLICT, option.gameName() + " is no longer available, please update your cart");
            }
            order.addItem(new OrderItem(order, option.gameId(), option.platform(), option.accountType(), option.price(), cartItem.getQuantity()));
            reservationLines.add(new ReserveRequest.Line(option.id(), cartItem.getQuantity()));
        }

        applyOptionalDiscount(order, request == null ? null : request.discountCode());
        order = orderRepository.save(order);
        inventoryOperations.reserve(order.getId(), reservationLines);
        cart.clear();
        return OrderResponse.from(order);
    }

    public List<OrderResponse> myOrders(Long customerId) {
        return orderRepository.findByCustomerIdOrderByCreatedAtDesc(customerId).stream()
                .map(OrderResponse::from)
                .toList();
    }

    public OrderResponse getOrder(Long orderId, Long userId, boolean isAdmin) {
        return OrderResponse.from(findOwnedOrder(orderId, userId, isAdmin));
    }

    @Transactional
    public OrderResponse cancelOrder(Long orderId, Long userId, boolean isAdmin) {
        findOwnedOrder(orderId, userId, isAdmin);
        Order order = orderRepository.findForUpdate(orderId).orElseThrow(this::orderNotFound);
        order.cancel();
        inventoryOperations.release(orderId);
        return OrderResponse.from(order);
    }

    public DeliveryInfoResponse deliveryInfo(Long orderId, Long customerId) {
        Order order = findOwnedOrder(orderId, customerId, false);
        if (order.getStatus() != OrderStatus.DELIVERED && order.getStatus() != OrderStatus.COMPLETED) {
            throw new BusinessException(HttpStatus.FORBIDDEN, "Account information is available after delivery");
        }
        LocalDateTime deliveredAt = (order.getDelivery() == null) ? order.getUpdatedAt() : order.getDelivery().getDeliveredAt();
        boolean includesFullAccount = order.getItems().stream().anyMatch(item -> item.getAccountType() == AccountType.FULL);
        if (!includesFullAccount) {
            return new DeliveryInfoResponse(
                    order.getOrderNumber(),
                    deliveredAt,
                    List.of(),
                    "Account credentials are not displayed on the website for Primary/Secondary accounts. Our employee contacts you directly to grant access."
            );
        }

        List<CredentialInfo> fullAccountCredentials = inventoryOperations.credentials(orderId).stream()
                .filter(credential -> isFullAccountOption(credential.productOptionId()))
                .toList();
        boolean includesSharedAccount = order.getItems().stream().anyMatch(item -> item.getAccountType() != AccountType.FULL);
        String noticeMessage = includesSharedAccount
                ? "Showing Full account credentials only. Primary/Secondary accounts are delivered directly by our employee."
                : null;
        return new DeliveryInfoResponse(order.getOrderNumber(), deliveredAt, fullAccountCredentials, noticeMessage);
    }

    public OrderSummary summary(Long orderId) {
        return OrderSummary.from(orderRepository.findById(orderId).orElseThrow(this::orderNotFound));
    }

    @Transactional
    public void setPaymentProcessing(Long orderId) {
        orderRepository.findForUpdate(orderId).orElseThrow(this::orderNotFound).markPaymentProcessing();
    }

    @Transactional
    public void applyPaymentResult(Long orderId, boolean paymentSucceeded) {
        Order order = orderRepository.findForUpdate(orderId).orElseThrow(this::orderNotFound);
        if (paymentSucceeded) {
            if (PAID_STATUSES.contains(order.getStatus())) {
                return;
            }
            if (!UNPAID_STATUSES.contains(order.getStatus())) {
                throw new BusinessException(HttpStatus.CONFLICT, "Order cannot receive a payment in status " + order.getStatus());
            }
            inventoryOperations.confirm(orderId);
            order.markPaid();
        } else {
            if (!UNPAID_STATUSES.contains(order.getStatus())) {
                throw new BusinessException(HttpStatus.CONFLICT,
                        "Order cannot receive a failed payment result in status " + order.getStatus());
            }
            order.markPaymentFailed();
            inventoryOperations.release(orderId);
        }
    }

    public List<OrderResponse> adminList(OrderStatus status) {
        List<Order> matchingOrders = (status == null)
                ? orderRepository.findAllByOrderByCreatedAtDesc()
                : orderRepository.findByStatusOrderByCreatedAtAsc(status);
        return matchingOrders.stream().map(OrderResponse::from).toList();
    }

    public Map<String, Long> statsByStatus() {
        Map<String, Long> countsByStatus = new LinkedHashMap<>();
        for (OrderStatus status : OrderStatus.values()) {
            countsByStatus.put(status.name(), 0L);
        }
        for (Object[] row : orderRepository.countByStatus()) {
            countsByStatus.put(((OrderStatus) row[0]).name(), (Long) row[1]);
        }
        return countsByStatus;
    }

    public SalesReport salesReport(LocalDate fromDate, LocalDate toDate) {
        validateDateRange(fromDate, toDate);
        LocalDateTime rangeStart = fromDate.atStartOfDay();
        LocalDateTime rangeEnd = toDate.atTime(LocalTime.MAX);
        List<Order> paidOrders = orderRepository.findByStatusInAndCreatedAtBetween(PAID_STATUSES, rangeStart, rangeEnd);
        return aggregateSalesReport(fromDate, toDate, paidOrders);
    }

    @Transactional
    public int expireStaleOrders() {
        LocalDateTime cutoffTime = LocalDateTime.now().minusMinutes(expiryMinutes);
        List<Order> expiredOrders = orderRepository.findByStatusInAndCreatedAtBefore(UNPAID_STATUSES, cutoffTime);
        for (Order order : expiredOrders) {
            order.expire();
            inventoryOperations.release(order.getId());
        }
        return expiredOrders.size();
    }

    private void applyOptionalDiscount(Order order, String rawDiscountCode) {
        if (rawDiscountCode != null && !rawDiscountCode.isBlank()) {
            String normalizedCode = rawDiscountCode.trim().toUpperCase();
            Discount discount = discountRepository.findByCode(normalizedCode)
                    .orElseThrow(() -> new BusinessException(HttpStatus.BAD_REQUEST, "Invalid discount code"));
            order.applyDiscount(discount);
        } else {
            order.calculateTotal();
        }
    }

    private boolean isFullAccountOption(Long productOptionId) {
        try {
            OptionInfo option = catalogLookup.option(productOptionId);
            return option != null && option.accountType() == AccountType.FULL;
        } catch (Exception ex) {
            return false;
        }
    }

    private void validateDateRange(LocalDate fromDate, LocalDate toDate) {
        if (toDate.isBefore(fromDate)) {
            throw new BusinessException(HttpStatus.BAD_REQUEST, "'to' must not be before 'from'");
        }
    }

    private SalesReport aggregateSalesReport(LocalDate fromDate, LocalDate toDate, List<Order> paidOrders) {
        BigDecimal totalRevenue = BigDecimal.ZERO;
        BigDecimal totalDiscounts = BigDecimal.ZERO;
        long totalUnitsSold = 0L;

        Map<Long, Long> unitsByGame = new HashMap<>();
        Map<Long, BigDecimal> revenueByGame = new HashMap<>();
        Map<String, Long> salesByAccountType = initializeEnumCounts(AccountType.values());
        Map<String, Long> salesByPlatform = initializeEnumCounts(Platform.values());

        for (Order order : paidOrders) {
            totalRevenue = totalRevenue.add(order.getTotalAmount());
            totalDiscounts = totalDiscounts.add(order.getDiscountAmount());
            for (OrderItem item : order.getItems()) {
                long quantity = item.getQuantity();
                totalUnitsSold += quantity;
                unitsByGame.merge(item.getGameId(), quantity, Long::sum);
                revenueByGame.merge(item.getGameId(), item.lineTotal(), BigDecimal::add);
                salesByAccountType.merge(item.getAccountType().name(), quantity, Long::sum);
                salesByPlatform.merge(item.getPlatform().name(), quantity, Long::sum);
            }
        }

        BigDecimal averageOrderValue = calculateAverageOrderValue(totalRevenue, paidOrders.size());
        List<SalesReport.TopGame> topGames = buildTopSellingGames(unitsByGame, revenueByGame);
        SalesReport.TopGame bestSeller = topGames.isEmpty() ? null : topGames.get(0);

        return new SalesReport(
                fromDate, toDate, paidOrders.size(), totalRevenue, averageOrderValue,
                totalUnitsSold, totalDiscounts, bestSeller, topGames, salesByAccountType, salesByPlatform
        );
    }

    private <E extends Enum<E>> Map<String, Long> initializeEnumCounts(E[] enumValues) {
        Map<String, Long> counts = new LinkedHashMap<>();
        for (E value : enumValues) {
            counts.put(value.name(), 0L);
        }
        return counts;
    }

    private BigDecimal calculateAverageOrderValue(BigDecimal totalRevenue, long paidOrderCount) {
        if (paidOrderCount == 0) {
            return BigDecimal.ZERO;
        }
        return totalRevenue.divide(BigDecimal.valueOf(paidOrderCount), MONEY_SCALE, RoundingMode.HALF_UP);
    }

    private List<SalesReport.TopGame> buildTopSellingGames(Map<Long, Long> unitsByGame, Map<Long, BigDecimal> revenueByGame) {
        return unitsByGame.entrySet().stream()
                .map(entry -> new SalesReport.TopGame(
                        entry.getKey(),
                        entry.getValue(),
                        revenueByGame.getOrDefault(entry.getKey(), BigDecimal.ZERO)
                ))
                .sorted(Comparator.comparingLong(SalesReport.TopGame::unitsSold).reversed()
                        .thenComparing(SalesReport.TopGame::revenue, Comparator.reverseOrder()))
                .limit(TOP_GAMES_LIMIT)
                .toList();
    }

    private BusinessException orderNotFound() {
        return new BusinessException(HttpStatus.NOT_FOUND, "Order not found");
    }

    private Order findOwnedOrder(Long orderId, Long userId, boolean isAdmin) {
        Order order = orderRepository.findById(orderId).orElseThrow(this::orderNotFound);
        if (!isAdmin && !order.getCustomerId().equals(userId)) {
            throw orderNotFound();
        }
        return order;
    }
}
