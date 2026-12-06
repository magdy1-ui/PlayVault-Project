package dto;

import jakarta.validation.Valid;
import jakarta.validation.constraints.*;
import java.util.List;

public record ReserveRequest(@NotNull Long orderId, @NotEmpty @Valid List<Line> items) {
    /** OCL: inv positiveQuantity: self.quantity > 0 */
    public record Line(@NotNull Long productOptionId, @Min(1) int quantity) {}
}
