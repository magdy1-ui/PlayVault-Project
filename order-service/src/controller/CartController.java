package controller;

import dto.*;
import service.CartService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.ExampleObject;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/carts/me")
@PreAuthorize("hasRole('CUSTOMER')")
@Tag(name = "Cart (Customer)", description = "Customer shopping cart operations")
public class CartController {
    private final CartService service;
    public CartController(CartService service) { this.service = service; }
    private Long uid(Authentication a) { return Long.valueOf(a.getName()); }

    @Operation(summary = "View my cart with current prices (FR-20)")
    @ApiResponse(responseCode = "200", description = "Current cart lines and subtotal", content = @Content(mediaType = "application/json", schema = @Schema(implementation = CartResponse.class)))
    @GetMapping public CartResponse get(Authentication a) { return service.getCart(uid(a)); }

    @Operation(summary = "Add an option to my cart; same option twice increases the quantity")
    @io.swagger.v3.oas.annotations.parameters.RequestBody(required = true, content = @Content(mediaType = "application/json",
            schema = @Schema(implementation = CartItemRequest.class),
            examples = @ExampleObject(value = "{\"productOptionId\":1,\"quantity\":1}")))
    @ApiResponses({
        @ApiResponse(responseCode = "201", description = "Item added to cart", content = @Content(mediaType = "application/json", schema = @Schema(implementation = CartResponse.class))),
        @ApiResponse(responseCode = "400", description = "Quantity must be between 1 and 10", content = @Content(mediaType = "application/json")),
        @ApiResponse(responseCode = "409", description = "Product option is inactive", content = @Content(mediaType = "application/json"))
    })
    @PostMapping("/items") @ResponseStatus(HttpStatus.CREATED)
    public CartResponse add(Authentication a, @Valid @RequestBody CartItemRequest r) { return service.addItem(uid(a), r); }

    @Operation(summary = "Change the quantity of a cart item")
    @io.swagger.v3.oas.annotations.parameters.RequestBody(required = true, content = @Content(mediaType = "application/json",
            schema = @Schema(implementation = CartItemUpdateRequest.class),
            examples = @ExampleObject(value = "{\"quantity\":2}")))
    @ApiResponses({
        @ApiResponse(responseCode = "200", description = "Cart item updated", content = @Content(mediaType = "application/json", schema = @Schema(implementation = CartResponse.class))),
        @ApiResponse(responseCode = "404", description = "Cart item not found", content = @Content(mediaType = "application/json"))
    })
    @PutMapping("/items/{itemId}")
    public CartResponse update(Authentication a, @PathVariable Long itemId, @Valid @RequestBody CartItemUpdateRequest r) { return service.updateItem(uid(a), itemId, r); }

    @Operation(summary = "Remove an item from my cart")
    @ApiResponses({
        @ApiResponse(responseCode = "200", description = "Cart item removed", content = @Content(mediaType = "application/json", schema = @Schema(implementation = CartResponse.class))),
        @ApiResponse(responseCode = "404", description = "Cart item not found", content = @Content(mediaType = "application/json"))
    })
    @DeleteMapping("/items/{itemId}")
    public CartResponse remove(Authentication a, @PathVariable Long itemId) { return service.deleteItem(uid(a), itemId); }

    @Operation(summary = "Empty my cart")
    @ApiResponse(responseCode = "204", description = "Cart cleared")
    @DeleteMapping @ResponseStatus(HttpStatus.NO_CONTENT)
    public void clear(Authentication a) { service.deleteAll(uid(a)); }
}
