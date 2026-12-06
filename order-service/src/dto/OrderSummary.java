package dto;

import entity.*;
import java.math.BigDecimal;

/** Small view of an order for the Payment Service. */
public record OrderSummary(Long id, Long customerId, BigDecimal totalAmount, OrderStatus status) {
    public static OrderSummary from(Order o) { return new OrderSummary(o.getId(), o.getCustomerId(), o.getTotalAmount(), o.getStatus()); }
}
