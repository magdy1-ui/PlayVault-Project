package dto;

import entity.*;
import io.swagger.v3.oas.annotations.media.Schema;
import java.time.LocalDateTime;

/** Never contains the account credentials (FR-19). */
@Schema(description = "Inventory stock item metadata (credentials redacted)")
public record ItemResponse(
        @Schema(example = "10") Long id,
        @Schema(example = "1") Long productOptionId,
        @Schema(example = "AVAILABLE") InventoryStatus status,
        @Schema(example = "null") Long reservedOrderId,
        @Schema(example = "null") LocalDateTime reservedUntil,
        @Schema(example = "2026-12-04T12:05:00") LocalDateTime createdAt,
        @Schema(example = "2026-12-04T12:05:00") LocalDateTime updatedAt) {
    public static ItemResponse from(InventoryItem i) {
        return new ItemResponse(i.getId(), i.getProductOptionId(), i.getStatus(), i.getReservedOrderId(),
                i.getReservedUntil(), i.getCreatedAt(), i.getUpdatedAt());
    }
}
