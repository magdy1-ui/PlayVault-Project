package dto;

import entity.ConsoleCompatibility;
import io.swagger.v3.oas.annotations.media.Schema;
import java.util.List;

@Schema(description = "Catalog game representation with purchasing editions")
public record GameResponse(
        @Schema(example = "1") Long id,
        @Schema(example = "God of War Ragnarok") String name,
        @Schema(example = "Embark on an epic Norse journey across the Nine Realms.") String description,
        @Schema(example = "true") boolean hasImage,
        @Schema(example = "1") Long categoryId,
        @Schema(example = "Action & Adventure") String categoryName,
        @Schema(example = "BOTH") ConsoleCompatibility compatibility,
        @Schema(example = "true") boolean active,
        List<OptionResponse> options
) {}
