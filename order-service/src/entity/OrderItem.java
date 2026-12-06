package entity;

import jakarta.persistence.*;
import java.math.BigDecimal;

@Entity
@Table(name = "order_items")
public class OrderItem {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY) private Long id;
    @ManyToOne(optional = false) @JoinColumn(name = "order_id") private Order order;
    @Column(name = "game_id", nullable = false) private Long gameId;
    @Enumerated(EnumType.STRING) @Column(nullable = false, length = 10) private Platform platform;
    @Enumerated(EnumType.STRING) @Column(name = "account_type", nullable = false, length = 20) private AccountType accountType;
    @Column(name = "unit_price", nullable = false, precision = 10, scale = 2) private BigDecimal unitPrice;
    @Column(nullable = false) private int quantity;

    protected OrderItem() {}
    public OrderItem(Order order, Long gameId, Platform platform, AccountType accountType, BigDecimal unitPrice, int quantity) {
        this.order = order; this.gameId = gameId; this.platform = platform;
        this.accountType = accountType; this.unitPrice = unitPrice; this.quantity = quantity;
    }
    public BigDecimal lineTotal() { return unitPrice.multiply(BigDecimal.valueOf(quantity)); }

    public Long getGameId() { return gameId; }
    public Platform getPlatform() { return platform; }
    public AccountType getAccountType() { return accountType; }
    public BigDecimal getUnitPrice() { return unitPrice; }
    public int getQuantity() { return quantity; }
}
