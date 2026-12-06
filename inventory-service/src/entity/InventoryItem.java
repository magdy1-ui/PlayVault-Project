package entity;

import exception.BusinessException;
import jakarta.persistence.*;
import org.springframework.http.HttpStatus;
import java.time.LocalDateTime;

@Entity
@Table(name = "inventory_items")
public class InventoryItem {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY) private Long id;
    @Column(name = "product_option_id", nullable = false) private Long productOptionId;
    @Column(name = "account_credentials", nullable = false, columnDefinition = "TEXT") private String accountCredentials;
    @Enumerated(EnumType.STRING) @Column(nullable = false, length = 20) private InventoryStatus status = InventoryStatus.AVAILABLE;
    @Column(name = "reserved_order_id") private Long reservedOrderId;
    @Column(name = "reserved_until") private LocalDateTime reservedUntil;
    @Column(name = "created_at", nullable = false, updatable = false) private LocalDateTime createdAt = LocalDateTime.now();
    @Column(name = "updated_at", nullable = false) private LocalDateTime updatedAt = LocalDateTime.now();

    protected InventoryItem() {}
    public InventoryItem(Long productOptionId, String accountCredentials) {
        this.productOptionId = productOptionId; this.accountCredentials = accountCredentials;
    }

    @PreUpdate void touch() { this.updatedAt = LocalDateTime.now(); }

    public boolean isAvailable() { return status == InventoryStatus.AVAILABLE; }

    /** OCL: context InventoryItem::reserve(orderId, until)
     *  pre  isAvailable: self.status = AVAILABLE                          (BR-01)
     *  post reserved:    self.status = RESERVED and self.reservedOrderId = orderId */
    public void reserve(Long orderId, LocalDateTime until) {
        if (!isAvailable()) throw new BusinessException(HttpStatus.CONFLICT, "Inventory item " + id + " is not available");
        this.status = InventoryStatus.RESERVED; this.reservedOrderId = orderId; this.reservedUntil = until;
    }
    public void release() {
        if (status != InventoryStatus.RESERVED) throw new BusinessException(HttpStatus.CONFLICT, "Only reserved items can be released");
        this.status = InventoryStatus.AVAILABLE; this.reservedOrderId = null; this.reservedUntil = null;
    }
    public void markSold() {
        if (status != InventoryStatus.RESERVED) throw new BusinessException(HttpStatus.CONFLICT, "Only reserved items can be sold");
        this.status = InventoryStatus.SOLD; this.reservedUntil = null;
    }
    public void changeCredentials(String credentials) { this.accountCredentials = credentials; }

    public Long getId() { return id; }
    public Long getProductOptionId() { return productOptionId; }
    public String getAccountCredentials() { return accountCredentials; }
    public InventoryStatus getStatus() { return status; }
    public Long getReservedOrderId() { return reservedOrderId; }
    public LocalDateTime getReservedUntil() { return reservedUntil; }
    public LocalDateTime getCreatedAt() { return createdAt; }
    public LocalDateTime getUpdatedAt() { return updatedAt; }
}
