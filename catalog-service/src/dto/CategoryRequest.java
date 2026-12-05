package dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.*;

@Schema(description = "Category creation or update payload")
public record CategoryRequest(
        @Schema(description = "Unique category name", example = "Action & Adventure")
        @NotBlank @Size(max = 100) String name,
        @Schema(description = "Category summary", example = "Story-driven PS4 and PS5 action games")
        @Size(max = 255) String description) {}
