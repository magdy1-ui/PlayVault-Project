package dto;

import entity.*;
import io.swagger.v3.oas.annotations.media.Schema;
import java.math.BigDecimal;
import java.util.List;

@Schema(description = "Customer shopping cart with live catalog prices")
public record CartResponse(
        List<Line> items,
        @Schema(example = "1400.00") BigDecimal subtotal) {
    @Schema(description = "Single line item in the cart")
    public record Line(
            @Schema(example = "1") Long itemId,
            @Schema(example = "1") Long productOptionId,
            @Schema(example = "1") Long gameId,
            @Schema(example = "God of War Ragnarok") String gameName,
            @Schema(example = "PS5") Platform platform,
            @Schema(example = "PRIMARY") AccountType accountType,
            @Schema(example = "1400.00") BigDecimal unitPrice,
            @Schema(example = "1") int quantity,
            @Schema(example = "1400.00") BigDecimal lineTotal,
            @Schema(example = "true") Boolean available) {}
}
