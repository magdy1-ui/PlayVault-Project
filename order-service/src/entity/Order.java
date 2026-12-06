package entity;

import exception.BusinessException;
import jakarta.persistence.*;
import org.springframework.http.HttpStatus;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.*;

/** "Order" is a reserved word in JPQL, so the JPA entity name is PurchaseOrder (table: orders). */
@Entity(name = "PurchaseOrder")
@Table(name = "orders")
public class Order {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY) private Long id;
    @Column(name = "order_number", nullable = false, unique = true, length = 30) private String orderNumber;
    @Column(name = "customer_id", nullable = false) private Long customerId;
    @ManyToOne @JoinColumn(name = "discount_id") private Discount discount;
    @Column(name = "total_amount", nullable = false, precision = 10, scale = 2) private BigDecimal totalAmount = BigDecimal.ZERO;
    @Column(name = "discount_amount", nullable = false, precision = 10, scale = 2) private BigDecimal discountAmount = BigDecimal.ZERO;
    @Enumerated(EnumType.STRING) @Column(nullable = false, length = 25) private OrderStatus status = OrderStatus.PENDING_PAYMENT;
    @Column(name = "created_at", nullable = false, updatable = false) private LocalDateTime createdAt = LocalDateTime.now();
    @Column(name = "updated_at", nullable = false) private LocalDateTime updatedAt = LocalDateTime.now();
    @OneToMany(mappedBy = "order", cascade = CascadeType.ALL, orphanRemoval = true) private List<OrderItem> items = new ArrayList<>();
    @OneToOne(mappedBy = "order") private Delivery delivery;

    protected Order() {}
    public Order(Long customerId) {
        this.customerId = customerId;
        this.orderNumber = "PV-" + UUID.randomUUID().toString().substring(0, 8).toUpperCase();
    }

    @PreUpdate void touch() { this.updatedAt = LocalDateTime.now(); }

    public void addItem(OrderItem item) { items.add(item); }
    public BigDecimal subtotal() { return items.stream().map(OrderItem::lineTotal).reduce(BigDecimal.ZERO, BigDecimal::add); }

    public void applyDiscount(Discount d) { this.discount = d; this.discountAmount = d.applyTo(subtotal()); calculateTotal(); }

    /** OCL: inv nonNegativeTotal: self.totalAmount >= 0   (BR-11) */
    public void calculateTotal() {
        BigDecimal t = subtotal().subtract(discountAmount);
        this.totalAmount = t.signum() < 0 ? BigDecimal.ZERO : t;
    }

    private BusinessException conflict(String m) { return new BusinessException(HttpStatus.CONFLICT, m); }
    private boolean unpaid() { return status == OrderStatus.PENDING_PAYMENT || status == OrderStatus.PAYMENT_PROCESSING; }

    public void markPaymentProcessing() { if (status == OrderStatus.PENDING_PAYMENT) status = OrderStatus.PAYMENT_PROCESSING; }

    /** OCL: context Order::markPaid pre payable: status = PENDING_PAYMENT or PAYMENT_PROCESSING   (BR-04)
     *       post queued: status = AWAITING_DELIVERY   (the PAID step and "enter the delivery pool" happen together) */
    public void markPaid() {
        if (!unpaid()) throw conflict("Order cannot receive a payment in status " + status);
        this.status = OrderStatus.AWAITING_DELIVERY;
    }
    public void markPaymentFailed() { if (unpaid()) this.status = OrderStatus.PAYMENT_FAILED; }
    public void expire() { if (unpaid()) this.status = OrderStatus.EXPIRED; }

    /** BR-08: delivered orders can never be cancelled; paid orders are not cancellable either (no refund flow). */
    public boolean canBeCancelled() { return unpaid(); }
    public void cancel() {
        if (!canBeCancelled()) throw conflict("Order cannot be cancelled in status " + status);
        this.status = OrderStatus.CANCELLED;
    }

    /** OCL: context Order::claimBy(employeeId) pre inPool: status = AWAITING_DELIVERY   (BR-05)
     *       post claimed: status = IN_DELIVERY and delivery.employeeId = employeeId */
    public Delivery claimBy(Long employeeId) {
        if (status != OrderStatus.AWAITING_DELIVERY) throw conflict("Order is not in the pool (already picked by another employee or not paid)");
        this.status = OrderStatus.IN_DELIVERY;
        this.delivery = new Delivery(this, employeeId);
        return delivery;
    }
    /** BR-03: only an order that went through payment -> pool -> claim can reach DELIVERED. */
    public void markDelivered() {
        if (status != OrderStatus.IN_DELIVERY) throw conflict("Order is not in delivery");
        this.status = OrderStatus.DELIVERED;
    }

    public Long getId() { return id; }
    public String getOrderNumber() { return orderNumber; }
    public Long getCustomerId() { return customerId; }
    public BigDecimal getTotalAmount() { return totalAmount; }
    public BigDecimal getDiscountAmount() { return discountAmount; }
    public OrderStatus getStatus() { return status; }
    public LocalDateTime getCreatedAt() { return createdAt; }
    public LocalDateTime getUpdatedAt() { return updatedAt; }
    public List<OrderItem> getItems() { return items; }
    public Delivery getDelivery() { return delivery; }
}
