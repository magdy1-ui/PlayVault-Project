package service;

import dto.*;
import entity.*;
import exception.BusinessException;
import repository.*;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.util.*;

@Service
public class EmployeeOrderService {
    private final OrderRepository orders;
    private final DeliveryRepository deliveries;
    private final InventoryOps inventory;
    private final UserLookup users;

    public EmployeeOrderService(OrderRepository orders, DeliveryRepository deliveries, InventoryOps inventory, UserLookup users) {
        this.orders = orders; this.deliveries = deliveries; this.inventory = inventory; this.users = users;
    }

    private List<OrderResponse> enrich(List<Order> list) {
        Map<Long, UserContactInfo> contacts = users.contacts(list.stream().map(Order::getCustomerId).toList());
        return list.stream().map(o -> OrderResponse.from(o, contacts.get(o.getCustomerId()))).toList();
    }

    private OrderResponse enrich(Order o) {
        return OrderResponse.from(o, users.contact(o.getCustomerId()));
    }

    /** FR-27: every paid order that nobody has picked yet. */
    public List<OrderResponse> pool() {
        return enrich(orders.findByStatusOrderByCreatedAtAsc(OrderStatus.AWAITING_DELIVERY));
    }

    /** FR-28: the row lock makes two simultaneous claims run one after the other; the second one gets 409. */
    @Transactional
    public OrderResponse claimOrder(Long employeeId, Long orderId) {
        Order o = orders.findForUpdate(orderId).orElseThrow(() -> new BusinessException(HttpStatus.NOT_FOUND, "Order not found"));
        deliveries.save(o.claimBy(employeeId));
        return enrich(o);
    }

    public List<OrderResponse> mine(Long employeeId) {
        return enrich(deliveries.findByEmployeeIdAndStatusOrderByClaimedAtDesc(employeeId, DeliveryStatus.IN_PROGRESS)
                .stream().map(Delivery::getOrder).toList());
    }

    public List<OrderResponse> history(Long employeeId) {
        return enrich(deliveries.findByEmployeeIdAndStatusOrderByClaimedAtDesc(employeeId, DeliveryStatus.DELIVERED)
                .stream().map(Delivery::getOrder).toList());
    }

    /** BR-05: an employee only works on the orders they picked themselves. */
    private Delivery myOpenDelivery(Long employeeId, Long orderId) {
        Delivery d = deliveries.findByOrderId(orderId).orElseThrow(() -> new BusinessException(HttpStatus.FORBIDDEN, "You have not picked this order"));
        if (!d.getEmployeeId().equals(employeeId)) throw new BusinessException(HttpStatus.FORBIDDEN, "This order was picked by another employee");
        if (d.getStatus() != DeliveryStatus.IN_PROGRESS) throw new BusinessException(HttpStatus.CONFLICT, "Order is already delivered");
        return d;
    }

    public List<CredentialInfo> credentials(Long employeeId, Long orderId) {
        myOpenDelivery(employeeId, orderId);
        return inventory.credentials(orderId);
    }

    /** FR-29: records who delivered and when. */
    @Transactional
    public OrderResponse deliverOrder(Long employeeId, Long orderId) {
        Order o = orders.findForUpdate(orderId).orElseThrow(() -> new BusinessException(HttpStatus.NOT_FOUND, "Order not found"));
        Delivery d = myOpenDelivery(employeeId, orderId);
        o.markDelivered();
        d.complete();
        return enrich(o);
    }
}
