package dto;

import entity.*;
import io.swagger.v3.oas.annotations.media.Schema;
import java.math.BigDecimal;

/** available == null means "unknown" (inventory service unreachable). */
@Schema(description = "Game purchasing option with live availability")
public record OptionResponse(
        @Schema(example = "1") Long id,
        @Schema(example = "1") Long gameId,
        @Schema(example = "God of War Ragnarok") String gameName,
        @Schema(example = "PS5") Platform platform,
        @Schema(example = "PRIMARY") AccountType accountType,
        @Schema(example = "1400.00") BigDecimal price,
        @Schema(example = "true") boolean active,
        @Schema(example = "true") Boolean available) {
    public static OptionResponse from(ProductOption o, Boolean available) {
        return new OptionResponse(o.getId(), o.getGame().getId(), o.getGame().getName(), o.getPlatform(),
                o.getAccountType(), o.getPrice(), o.isActive(), available);
    }
}
