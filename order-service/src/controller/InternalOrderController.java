package controller;

import dto.*;
import service.OrderService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.web.bind.annotation.*;
import java.util.Map;

/** Service-to-service API for the Payment Service; protected by the internal service token. */
@RestController
@RequestMapping("/internal/orders")
@Tag(name = "Internal (service-to-service)")
public class InternalOrderController {
    private final OrderService service;
    public InternalOrderController(OrderService service) { this.service = service; }

    @Operation(summary = "Order id, owner, amount and status")
    @GetMapping("/{id}") public OrderSummary get(@PathVariable Long id) { return service.summary(id); }

    @Operation(summary = "A payment was started for this order")
    @PostMapping("/{id}/payment-processing")
    public Map<String, String> processing(@PathVariable Long id) { service.setPaymentProcessing(id); return Map.of("status", "ok"); }

    @Operation(summary = "Verified payment result: success -> order paid and stock sold; failure -> stock released")
    @PostMapping("/{id}/payment-result")
    public Map<String, String> result(@PathVariable Long id, @RequestBody PaymentResultRequest r) { service.applyPaymentResult(id, r.success()); return Map.of("status", "ok"); }
}
