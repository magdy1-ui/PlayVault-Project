package controller;

import dto.*;
import service.InventoryService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.*;
import java.util.*;

/** Service-to-service API protected by the shared internal service token. */
@RestController
@RequestMapping("/internal/inventory")
@Tag(name = "Internal (service-to-service)")
public class InternalInventoryController {
    private final InventoryService service;
    public InternalInventoryController(InventoryService service) { this.service = service; }

    @Operation(summary = "Available count per product option")
    @GetMapping("/availability")
    public Map<Long, Long> availability(@RequestParam List<Long> productOptionIds) { return service.availability(productOptionIds); }

    @Operation(summary = "Reserve stock for an order (409 if not enough)")
    @PostMapping("/reserve")
    public ReservationResponse reserve(@Valid @RequestBody ReserveRequest r) { return service.reserve(r); }

    @Operation(summary = "Release the reserved items of an order")
    @PostMapping("/release/{orderId}")
    public Map<String, Integer> release(@PathVariable Long orderId) { return Map.of("released", service.releaseOrder(orderId)); }

    @Operation(summary = "Mark the reserved items of an order as SOLD")
    @PostMapping("/confirm/{orderId}")
    public Map<String, Integer> confirm(@PathVariable Long orderId) { return Map.of("sold", service.confirmOrder(orderId)); }

    @Operation(summary = "Credentials of the sold items of an order")
    @GetMapping("/credentials/{orderId}")
    public List<CredentialResponse> credentials(@PathVariable Long orderId) { return service.credentials(orderId); }
}
