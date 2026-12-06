package entity;

import exception.BusinessException;
import jakarta.persistence.*;
import org.springframework.http.HttpStatus;
import java.time.LocalDateTime;
import java.util.*;

@Entity
@Table(name = "carts")
public class Cart {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY) private Long id;
    @Column(name = "customer_id", nullable = false, unique = true) private Long customerId;
    @Column(name = "created_at", nullable = false, updatable = false) private LocalDateTime createdAt = LocalDateTime.now();
    @OneToMany(mappedBy = "cart", cascade = CascadeType.ALL, orphanRemoval = true) private List<CartItem> items = new ArrayList<>();

    protected Cart() {}
    public Cart(Long customerId) { this.customerId = customerId; }

    /** Adding an option that is already in the cart increases its quantity. */
    public void addItem(Long productOptionId, int quantity) {
        for (CartItem i : items)
            if (i.getProductOptionId().equals(productOptionId)) { i.changeQuantity(i.getQuantity() + quantity); return; }
        items.add(new CartItem(this, productOptionId, quantity));
    }
    public CartItem findItem(Long itemId) {
        return items.stream().filter(i -> Objects.equals(i.getId(), itemId)).findFirst()
                .orElseThrow(() -> new BusinessException(HttpStatus.NOT_FOUND, "Cart item not found"));
    }
    public void removeItem(Long itemId) { items.remove(findItem(itemId)); }
    public void clear() { items.clear(); }

    public Long getId() { return id; }
    public Long getCustomerId() { return customerId; }
    public List<CartItem> getItems() { return items; }
}
