package entity;

import exception.BusinessException;
import jakarta.persistence.*;
import org.springframework.http.HttpStatus;

@Entity
@Table(name = "cart_items")
public class CartItem {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY) private Long id;
    @ManyToOne(optional = false) @JoinColumn(name = "cart_id") private Cart cart;
    @Column(name = "product_option_id", nullable = false) private Long productOptionId;
    @Column(nullable = false) private int quantity;

    protected CartItem() {}
    public CartItem(Cart cart, Long productOptionId, int quantity) {
        this.cart = cart; this.productOptionId = productOptionId; changeQuantity(quantity);
    }
    /** OCL: inv validQuantity: self.quantity >= 1 and self.quantity <= 10 */
    public void changeQuantity(int quantity) {
        if (quantity < 1 || quantity > 10) throw new BusinessException(HttpStatus.BAD_REQUEST, "Quantity must be between 1 and 10");
        this.quantity = quantity;
    }
    public Long getId() { return id; }
    public Long getProductOptionId() { return productOptionId; }
    public int getQuantity() { return quantity; }
}
