package dto;

import entity.*;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.*;
import java.math.BigDecimal;

@Schema(description = "New purchasing edition option for a game")
public record OptionRequest(
        @Schema(description = "Target console platform", example = "PS5")
        @NotNull Platform platform,
        @Schema(description = "Digital account access tier", example = "PRIMARY")
        @NotNull AccountType accountType,
        @Schema(description = "Edition price in EGP", example = "1400.00")
        @NotNull @Positive @Digits(integer = 8, fraction = 2) BigDecimal price) {}
