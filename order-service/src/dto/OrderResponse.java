package dto;

import entity.*;
import io.swagger.v3.oas.annotations.media.Schema;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

@Schema(description = "Order summary with line items, totals, and fulfillment status")
public record OrderResponse(
        @Schema(example = "5") Long id,
        @Schema(example = "PV-A1B2C3D4") String orderNumber,
        @Schema(example = "2") Long customerId,
        @Schema(example = "Mohamed Magdy") String customerName,
        @Schema(example = "mohamed@playvault.com") String customerEmail,
        @Schema(example = "01012345678") String customerPhone,
        @Schema(example = "AWAITING_DELIVERY") OrderStatus status,
        @Schema(example = "1260.00") BigDecimal totalAmount,
        @Schema(example = "140.00") BigDecimal discountAmount,
        @Schema(example = "2026-12-04T12:15:00") LocalDateTime createdAt,
        @Schema(example = "2026-12-04T12:16:00") LocalDateTime updatedAt,
        List<Item> items,
        @Schema(example = "3") Long employeeId,
        @Schema(example = "null") LocalDateTime deliveredAt) {
    @Schema(description = "Purchased edition line item")
    public record Item(
            @Schema(example = "1") Long gameId,
            @Schema(example = "PS5") Platform platform,
            @Schema(example = "PRIMARY") AccountType accountType,
            @Schema(example = "1400.00") BigDecimal unitPrice,
            @Schema(example = "1") int quantity,
            @Schema(example = "1400.00") BigDecimal lineTotal) {}

    public static OrderResponse from(Order o) {
        return from(o, null);
    }

    public static OrderResponse from(Order o, UserContactInfo c) {
        Delivery d = o.getDelivery();
        return new OrderResponse(
                o.getId(), o.getOrderNumber(), o.getCustomerId(),
                c == null ? null : c.fullName(),
                c == null ? null : c.email(),
                c == null ? null : c.phone(),
                o.getStatus(), o.getTotalAmount(),
                o.getDiscountAmount(), o.getCreatedAt(), o.getUpdatedAt(),
                o.getItems().stream().map(i -> new Item(i.getGameId(), i.getPlatform(), i.getAccountType(), i.getUnitPrice(), i.getQuantity(), i.lineTotal())).toList(),
                d == null ? null : d.getEmployeeId(), d == null ? null : d.getDeliveredAt());
    }
}
