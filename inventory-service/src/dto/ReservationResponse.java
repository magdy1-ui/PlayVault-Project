package dto;

import java.time.LocalDateTime;
import java.util.List;

public record ReservationResponse(Long orderId, LocalDateTime reservedUntil, List<ReservedItem> items) {
    public record ReservedItem(Long inventoryItemId, Long productOptionId) {}
}
