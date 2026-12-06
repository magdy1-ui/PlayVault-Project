package dto;

import java.util.List;

public record ReserveRequest(Long orderId, List<Line> items) {
    public record Line(Long productOptionId, int quantity) {}
}
