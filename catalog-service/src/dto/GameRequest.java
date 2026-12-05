package dto;

import entity.ConsoleCompatibility;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.*;

@Schema(description = "Game creation or update payload")
public record GameRequest(
        @Schema(description = "Official game title", example = "God of War Ragnarok")
        @NotBlank @Size(max = 150) String name,
        @Schema(description = "Game overview and edition notes", example = "Embark on an epic Norse journey across the Nine Realms.")
        String description,
        @Schema(description = "Target category ID", example = "1")
        @NotNull Long categoryId,
        @Schema(description = "Supported PlayStation consoles", example = "BOTH")
        ConsoleCompatibility compatibility
) {}
