package dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.*;
import java.math.BigDecimal;
import java.time.LocalDate;

@Schema(description = "Promotional discount code creation or update payload")
public record DiscountRequest(
        @Schema(description = "Unique promo code", example = "WELCOME10")
        @NotBlank @Size(max = 30) String code,
        @Schema(description = "Discount percentage (0.01 to 100.00)", example = "10.00")
        @NotNull @DecimalMin(value = "0.01") @DecimalMax("100.00") BigDecimal percentage,
        @Schema(description = "Validity start date (inclusive)", example = "2026-01-01")
        @NotNull LocalDate startDate,
        @Schema(description = "Validity end date (inclusive)", example = "2027-12-31")
        @NotNull LocalDate endDate) {}
