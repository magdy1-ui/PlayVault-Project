package controller;

import dto.*;
import entity.PaymentStatus;
import service.PaymentService;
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
import java.util.*;

@RestController
@RequestMapping("/api/payments")
@Tag(name = "Payments", description = "Payment initiation, outcome simulation, and transaction history")
public class PaymentController {
    private final PaymentService service;
    public PaymentController(PaymentService service) { this.service = service; }
    private Long uid(Authentication a) { return Long.valueOf(a.getName()); }
    private boolean admin(Authentication a) { return a.getAuthorities().stream().anyMatch(x -> x.getAuthority().equals("ROLE_ADMIN")); }

    @Operation(summary = "Start the payment of one of my orders; returns the simulation link (FR-32)")
    @io.swagger.v3.oas.annotations.parameters.RequestBody(required = true, content = @Content(mediaType = "application/json",
            schema = @Schema(implementation = PaymentRequest.class),
            examples = @ExampleObject(value = "{\"orderId\":5}")))
    @ApiResponses({
        @ApiResponse(responseCode = "201", description = "Payment created", content = @Content(mediaType = "application/json", schema = @Schema(implementation = PaymentResponse.class))),
        @ApiResponse(responseCode = "404", description = "Order not found", content = @Content(mediaType = "application/json")),
        @ApiResponse(responseCode = "409", description = "Order is not waiting for payment", content = @Content(mediaType = "application/json",
                examples = @ExampleObject(value = "{\"status\":409,\"message\":\"Order cannot be paid in status AWAITING_DELIVERY\"}")))
    })
    @PreAuthorize("hasRole('CUSTOMER')")
    @PostMapping @ResponseStatus(HttpStatus.CREATED)
    public PaymentResponse create(Authentication a, @Valid @RequestBody PaymentRequest r) { return service.createPayment(uid(a), r.orderId()); }

    @Operation(summary = "Simulate payment outcome (success or failure) for my payment")
    @ApiResponses({
        @ApiResponse(responseCode = "200", description = "Simulation result applied to payment and order", content = @Content(mediaType = "application/json", schema = @Schema(implementation = PaymentResponse.class))),
        @ApiResponse(responseCode = "404", description = "Payment not found", content = @Content(mediaType = "application/json")),
        @ApiResponse(responseCode = "409", description = "Order cannot accept this payment result", content = @Content(mediaType = "application/json"))
    })
    @PreAuthorize("hasRole('CUSTOMER')")
    @PostMapping("/{id}/simulate")
    public PaymentResponse simulate(Authentication a, @PathVariable Long id, @RequestParam(defaultValue = "true") boolean success) {
        return service.simulatePayment(uid(a), id, success);
    }

    @Operation(summary = "Payment history of an order: owner or Admin (FR-37)")
    @ApiResponses({
        @ApiResponse(responseCode = "200", description = "Payment attempts for the order", content = @Content(mediaType = "application/json",
                array = @ArraySchema(schema = @Schema(implementation = PaymentResponse.class)))),
        @ApiResponse(responseCode = "404", description = "Order not found", content = @Content(mediaType = "application/json"))
    })
    @PreAuthorize("hasAnyRole('CUSTOMER','ADMIN')")
    @GetMapping("/order/{orderId}")
    public List<PaymentResponse> history(Authentication a, @PathVariable Long orderId) { return service.history(orderId, uid(a), admin(a)); }

    @Operation(summary = "Monitor all payments, optionally by status (Admin)")
    @ApiResponses({
        @ApiResponse(responseCode = "200", description = "All payments", content = @Content(mediaType = "application/json",
                array = @ArraySchema(schema = @Schema(implementation = PaymentResponse.class)))),
        @ApiResponse(responseCode = "403", description = "Admin role required", content = @Content(mediaType = "application/json"))
    })
    @PreAuthorize("hasRole('ADMIN')")
    @GetMapping
    public List<PaymentResponse> list(@RequestParam(required = false) PaymentStatus status) { return service.list(status); }
}
