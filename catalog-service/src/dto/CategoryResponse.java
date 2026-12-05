package dto;

import entity.Category;
import io.swagger.v3.oas.annotations.media.Schema;

@Schema(description = "Catalog category details")
public record CategoryResponse(
        @Schema(example = "1") Long id,
        @Schema(example = "Action & Adventure") String name,
        @Schema(example = "Story-driven PS4 and PS5 action games") String description) {
    public static CategoryResponse from(Category c) { return new CategoryResponse(c.getId(), c.getName(), c.getDescription()); }
}
