package dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.Size;

@Schema(description = "Optional checkout payload containing a promotional discount code")
public record CheckoutRequest(
        @Schema(description = "Optional promo code", example = "WELCOME10")
        @Size(max = 30) String discountCode) {}
