package entity;

import exception.BusinessException;
import jakarta.persistence.*;
import org.springframework.http.HttpStatus;
import java.math.BigDecimal;

@Entity
@Table(name = "product_options",
       uniqueConstraints = @UniqueConstraint(columnNames = {"game_id", "platform", "account_type"}))
public class ProductOption {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY) private Long id;
    @ManyToOne(optional = false) @JoinColumn(name = "game_id") private Game game;
    @Enumerated(EnumType.STRING) @Column(nullable = false, length = 10) private Platform platform;
    @Enumerated(EnumType.STRING) @Column(name = "account_type", nullable = false, length = 20) private AccountType accountType;
    @Column(nullable = false, precision = 10, scale = 2) private BigDecimal price;
    @Column(nullable = false) private boolean active = true;

    protected ProductOption() {}
    public ProductOption(Game game, Platform platform, AccountType accountType, BigDecimal price) {
        this.game = game; this.platform = platform; this.accountType = accountType; changePrice(price);
    }

    /** OCL: context ProductOption::changePrice(newPrice) pre positivePrice: newPrice > 0 */
    public void changePrice(BigDecimal newPrice) {
        if (newPrice == null || newPrice.signum() <= 0)
            throw new BusinessException(HttpStatus.BAD_REQUEST, "Price must be greater than zero");
        this.price = newPrice;
    }
    public void activate() { this.active = true; }
    public void deactivate() { this.active = false; }

    public Long getId() { return id; }
    public Game getGame() { return game; }
    public Platform getPlatform() { return platform; }
    public AccountType getAccountType() { return accountType; }
    public BigDecimal getPrice() { return price; }
    public boolean isActive() { return active; }
}
