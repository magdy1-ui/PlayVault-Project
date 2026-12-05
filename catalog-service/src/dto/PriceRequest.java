package dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.*;
import java.math.BigDecimal;

@Schema(description = "Updated price payload in EGP")
public record PriceRequest(
        @Schema(description = "New positive price in EGP", example = "1250.00")
        @NotNull @Positive @Digits(integer = 8, fraction = 2) BigDecimal price) {}
