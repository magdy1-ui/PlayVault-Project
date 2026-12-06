package entity;

import jakarta.persistence.*;
import java.time.LocalDateTime;

@Entity
@Table(name = "deliveries")
public class Delivery {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY) private Long id;
    @OneToOne(optional = false) @JoinColumn(name = "order_id", unique = true) private Order order;
    @Column(name = "employee_id", nullable = false) private Long employeeId;
    @Enumerated(EnumType.STRING) @Column(nullable = false, length = 20) private DeliveryStatus status = DeliveryStatus.IN_PROGRESS;
    @Column(name = "claimed_at", nullable = false) private LocalDateTime claimedAt = LocalDateTime.now();
    @Column(name = "delivered_at") private LocalDateTime deliveredAt;

    protected Delivery() {}
    public Delivery(Order order, Long employeeId) { this.order = order; this.employeeId = employeeId; }
    public void complete() { this.status = DeliveryStatus.DELIVERED; this.deliveredAt = LocalDateTime.now(); }

    public Order getOrder() { return order; }
    public Long getEmployeeId() { return employeeId; }
    public DeliveryStatus getStatus() { return status; }
    public LocalDateTime getClaimedAt() { return claimedAt; }
    public LocalDateTime getDeliveredAt() { return deliveredAt; }
}
