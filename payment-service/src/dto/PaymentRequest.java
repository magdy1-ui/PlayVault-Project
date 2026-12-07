package dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotNull;

@Schema(description = "Payload to initiate payment for a pending customer order")
public record PaymentRequest(
        @Schema(description = "Order ID awaiting payment", example = "5")
        @NotNull Long orderId) {}
