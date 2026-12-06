package service;

import dto.*;
import entity.*;
import exception.BusinessException;
import repository.CartRepository;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.List;

@Service
public class CartService {
    private final CartRepository carts;
    private final CatalogLookup catalog;
    public CartService(CartRepository carts, CatalogLookup catalog) { this.carts = carts; this.catalog = catalog; }

    private Cart cartOf(Long customerId) {
        return carts.findByCustomerId(customerId).orElseGet(() -> carts.save(new Cart(customerId)));
    }

    private CartResponse toResponse(Cart c) {
        List<CartResponse.Line> lines = c.getItems().stream().map(i -> {
            OptionInfo o = catalog.option(i.getProductOptionId());
            BigDecimal total = o.price().multiply(BigDecimal.valueOf(i.getQuantity()));
            return new CartResponse.Line(i.getId(), o.id(), o.gameId(), o.gameName(), o.platform(), o.accountType(),
                    o.price(), i.getQuantity(), total, o.available());
        }).toList();
        return new CartResponse(lines, lines.stream().map(CartResponse.Line::lineTotal).reduce(BigDecimal.ZERO, BigDecimal::add));
    }

    @Transactional
    public CartResponse getCart(Long customerId) { return toResponse(cartOf(customerId)); }

    @Transactional
    public CartResponse addItem(Long customerId, CartItemRequest r) {
        OptionInfo o = catalog.option(r.productOptionId());
        if (!o.active()) throw new BusinessException(HttpStatus.CONFLICT, "This option is not available for purchase");
        Cart c = cartOf(customerId);
        c.addItem(r.productOptionId(), r.quantity());
        return toResponse(carts.saveAndFlush(c));
    }

    @Transactional
    public CartResponse updateItem(Long customerId, Long itemId, CartItemUpdateRequest r) {
        Cart c = cartOf(customerId);
        c.findItem(itemId).changeQuantity(r.quantity());
        return toResponse(c);
    }

    @Transactional
    public CartResponse deleteItem(Long customerId, Long itemId) {
        Cart c = cartOf(customerId);
        c.removeItem(itemId);
        return toResponse(c);
    }

    @Transactional
    public void deleteAll(Long customerId) { cartOf(customerId).clear(); }
}
