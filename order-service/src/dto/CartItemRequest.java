package dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.*;

@Schema(description = "Payload to add a game edition to the customer cart")
public record CartItemRequest(
        @Schema(description = "Catalog product option ID", example = "1")
        @NotNull Long productOptionId,
        @Schema(description = "Quantity to add (1 to 10)", example = "1")
        @Min(1) @Max(10) int quantity) {}
