package dto;

import entity.*;
import io.swagger.v3.oas.annotations.media.Schema;
import java.math.BigDecimal;
import java.time.LocalDateTime;

/** paymentUrl is only filled when a payment is created: the customer is sent there to pay. */
@Schema(description = "Payment transaction details and simulation checkout URL")
public record PaymentResponse(
        @Schema(example = "8") Long id,
        @Schema(example = "5") Long orderId,
        @Schema(example = "PV-5-9F8E7D6C") String transactionReference,
        @Schema(example = "1260.00") BigDecimal amount,
        @Schema(example = "PROCESSING") PaymentStatus status,
        @Schema(example = "2026-12-04T12:16:00") LocalDateTime paymentDate,
        @Schema(example = "mock://pay/PV-5-9F8E7D6C") String paymentUrl) {
    public static PaymentResponse from(Payment p, String url) {
        return new PaymentResponse(p.getId(), p.getOrderId(), p.getTransactionReference(), p.getAmount(), p.getStatus(), p.getPaymentDate(), url);
    }
}
