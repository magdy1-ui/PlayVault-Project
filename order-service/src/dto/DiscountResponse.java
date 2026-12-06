package dto;

import entity.Discount;
import io.swagger.v3.oas.annotations.media.Schema;
import java.math.BigDecimal;
import java.time.LocalDate;

@Schema(description = "Promotional discount details")
public record DiscountResponse(
        @Schema(example = "1") Long id,
        @Schema(example = "WELCOME10") String code,
        @Schema(example = "10.00") BigDecimal percentage,
        @Schema(example = "2026-01-01") LocalDate startDate,
        @Schema(example = "2027-12-31") LocalDate endDate,
        @Schema(example = "true") boolean active) {
    public static DiscountResponse from(Discount d) {
        return new DiscountResponse(d.getId(), d.getCode(), d.getPercentage(), d.getStartDate(), d.getEndDate(), d.isActive());
    }
}
