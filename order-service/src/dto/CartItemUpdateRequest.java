package dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.*;

@Schema(description = "Payload to update quantity of an existing cart line")
public record CartItemUpdateRequest(
        @Schema(description = "Updated quantity (1 to 10)", example = "2")
        @Min(1) @Max(10) int quantity) {}
