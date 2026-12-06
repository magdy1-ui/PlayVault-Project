package entity;

import jakarta.persistence.*;
import java.time.LocalDateTime;

@Entity
@Table(name = "inventory_history")
public class InventoryHistory {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY) private Long id;
    @ManyToOne(optional = false) @JoinColumn(name = "inventory_item_id") private InventoryItem inventoryItem;
    @Column(name = "order_id") private Long orderId;
    @Enumerated(EnumType.STRING) @Column(name = "new_status", nullable = false, length = 20) private InventoryStatus newStatus;
    @Column(name = "changed_at", nullable = false) private LocalDateTime changedAt = LocalDateTime.now();

    protected InventoryHistory() {}
    public InventoryHistory(InventoryItem item, Long orderId, InventoryStatus newStatus) {
        this.inventoryItem = item; this.orderId = orderId; this.newStatus = newStatus;
    }
    public Long getId() { return id; }
    public Long getOrderId() { return orderId; }
    public InventoryStatus getNewStatus() { return newStatus; }
    public LocalDateTime getChangedAt() { return changedAt; }
}
