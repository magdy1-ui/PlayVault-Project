package controller;

import dto.*;
import service.OrderService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.media.ArraySchema;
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
import java.util.List;

@RestController
@RequestMapping("/api/orders")
@Tag(name = "Orders", description = "Customer checkout, order tracking, cancellation, and post-delivery credentials")
public class OrderController {
    private final OrderService service;
    public OrderController(OrderService service) { this.service = service; }
    private Long uid(Authentication a) { return Long.valueOf(a.getName()); }
    private boolean admin(Authentication a) { return a.getAuthorities().stream().anyMatch(x -> x.getAuthority().equals("ROLE_ADMIN")); }

    @Operation(summary = "Checkout: create an order from my cart and reserve stock (FR-22)")
    @io.swagger.v3.oas.annotations.parameters.RequestBody(required = false, content = @Content(mediaType = "application/json",
            schema = @Schema(implementation = CheckoutRequest.class),
            examples = @ExampleObject(name = "CheckoutWithDiscount", value = "{\"discountCode\":\"WELCOME10\"}")))
    @ApiResponses({
        @ApiResponse(responseCode = "201", description = "Order created and stock reserved", content = @Content(mediaType = "application/json", schema = @Schema(implementation = OrderResponse.class))),
        @ApiResponse(responseCode = "400", description = "Cart is empty or invalid discount code", content = @Content(mediaType = "application/json",
                examples = @ExampleObject(value = "{\"status\":400,\"message\":\"Cart is empty\"}"))),
        @ApiResponse(responseCode = "409", description = "Item unavailable, out of stock, or discount expired", content = @Content(mediaType = "application/json",
                examples = @ExampleObject(value = "{\"status\":409,\"message\":\"Not enough stock for product option 1\"}")))
    })
    @PreAuthorize("hasRole('CUSTOMER')")
    @PostMapping("/checkout") @ResponseStatus(HttpStatus.CREATED)
    public OrderResponse checkout(Authentication a, @Valid @RequestBody(required = false) CheckoutRequest r) { return service.createOrder(uid(a), r); }

    @Operation(summary = "My orders (FR-25)")
    @ApiResponse(responseCode = "200", description = "Customer order history", content = @Content(mediaType = "application/json",
            array = @ArraySchema(schema = @Schema(implementation = OrderResponse.class))))
    @PreAuthorize("hasRole('CUSTOMER')")
    @GetMapping("/my") public List<OrderResponse> my(Authentication a) { return service.myOrders(uid(a)); }

    @Operation(summary = "Order details: owner or Admin (BR-06)")
    @ApiResponses({
        @ApiResponse(responseCode = "200", description = "Order details", content = @Content(mediaType = "application/json", schema = @Schema(implementation = OrderResponse.class))),
        @ApiResponse(responseCode = "404", description = "Order not found (or owned by another customer)", content = @Content(mediaType = "application/json",
                examples = @ExampleObject(value = "{\"status\":404,\"message\":\"Order not found\"}")))
    })
    @PreAuthorize("hasAnyRole('CUSTOMER','ADMIN')")
    @GetMapping("/{id}") public OrderResponse get(Authentication a, @PathVariable Long id) { return service.getOrder(id, uid(a), admin(a)); }

    @Operation(summary = "Cancel an unpaid order (FR-31, BR-08)")
    @ApiResponses({
        @ApiResponse(responseCode = "200", description = "Order cancelled and reserved stock released", content = @Content(mediaType = "application/json", schema = @Schema(implementation = OrderResponse.class))),
        @ApiResponse(responseCode = "404", description = "Order not found", content = @Content(mediaType = "application/json")),
        @ApiResponse(responseCode = "409", description = "Paid or delivered orders cannot be cancelled", content = @Content(mediaType = "application/json",
                examples = @ExampleObject(value = "{\"status\":409,\"message\":\"Order cannot be cancelled in status AWAITING_DELIVERY\"}")))
    })
    @PreAuthorize("hasAnyRole('CUSTOMER','ADMIN')")
    @PostMapping("/{id}/cancel") public OrderResponse cancel(Authentication a, @PathVariable Long id) { return service.cancelOrder(id, uid(a), admin(a)); }

    @Operation(summary = "Delivered account information; 403 until delivered (FR-30, BR-07)")
    @ApiResponses({
        @ApiResponse(responseCode = "200", description = "FULL account credentials or direct-delivery notice for PRIMARY/SECONDARY", content = @Content(mediaType = "application/json", schema = @Schema(implementation = DeliveryInfoResponse.class))),
        @ApiResponse(responseCode = "403", description = "Order is not delivered yet", content = @Content(mediaType = "application/json",
                examples = @ExampleObject(value = "{\"status\":403,\"message\":\"Account information is available after delivery\"}"))),
        @ApiResponse(responseCode = "404", description = "Order not found", content = @Content(mediaType = "application/json"))
    })
    @PreAuthorize("hasRole('CUSTOMER')")
    @GetMapping("/{id}/delivery-info") public DeliveryInfoResponse delivery(Authentication a, @PathVariable Long id) { return service.deliveryInfo(id, uid(a)); }
}
