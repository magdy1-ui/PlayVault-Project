package dto;

import entity.*;
import io.swagger.v3.oas.annotations.media.Schema;
import java.time.LocalDateTime;

@Schema(description = "Immutable status transition record for an inventory item")
public record HistoryResponse(
        @Schema(example = "1") Long id,
        @Schema(example = "5") Long orderId,
        @Schema(example = "RESERVED") InventoryStatus newStatus,
        @Schema(example = "2026-12-04T12:15:00") LocalDateTime changedAt) {
    public static HistoryResponse from(InventoryHistory h) { return new HistoryResponse(h.getId(), h.getOrderId(), h.getNewStatus(), h.getChangedAt()); }
}
