package dto;

import io.swagger.v3.oas.annotations.media.Schema;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.Map;

@Schema(description = "Aggregated revenue, order volume, and top-selling game analytics")
public record SalesReport(
        @Schema(example = "2026-01-01") LocalDate from,
        @Schema(example = "2026-12-31") LocalDate to,
        @Schema(example = "24") long paidOrders,
        @Schema(example = "32400.00") BigDecimal revenue,
        @Schema(example = "1350.00") BigDecimal averageOrderValue,
        @Schema(example = "28") long totalUnitsSold,
        @Schema(example = "1800.00") BigDecimal totalDiscounts,
        TopGame bestSeller,
        List<TopGame> topGames,
        Map<String, Long> salesByAccountType,
        Map<String, Long> salesByPlatform
) {
    @Schema(description = "Top-performing game breakdown")
    public record TopGame(
            @Schema(example = "1") Long gameId,
            @Schema(example = "12") long unitsSold,
            @Schema(example = "16800.00") BigDecimal revenue) {}
}
