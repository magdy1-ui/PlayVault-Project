package controller;

import dto.*;
import entity.OrderStatus;
import service.OrderService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.media.ArraySchema;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.ExampleObject;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import java.time.LocalDate;
import java.util.*;

@RestController
@RequestMapping("/api/admin")
@PreAuthorize("hasRole('ADMIN')")
@Tag(name = "Admin dashboard", description = "Order oversight and sales analytics reports")
public class AdminController {
    private final OrderService service;
    public AdminController(OrderService service) { this.service = service; }

    @Operation(summary = "All orders, optionally by status; shows which employee handles each one (FR-26)")
    @ApiResponses({
        @ApiResponse(responseCode = "200", description = "Filtered orders list", content = @Content(mediaType = "application/json",
                array = @ArraySchema(schema = @Schema(implementation = OrderResponse.class)))),
        @ApiResponse(responseCode = "403", description = "Admin role required", content = @Content(mediaType = "application/json"))
    })
    @GetMapping("/orders") public List<OrderResponse> orders(@RequestParam(required = false) OrderStatus status) { return service.adminList(status); }

    @Operation(summary = "Order counts grouped by status (FR-38)")
    @ApiResponse(responseCode = "200", description = "Order counts per status", content = @Content(mediaType = "application/json",
            examples = @ExampleObject(value = "{\"PENDING_PAYMENT\":1,\"AWAITING_DELIVERY\":2,\"IN_DELIVERY\":1,\"DELIVERED\":15}")))
    @GetMapping("/orders/stats") public Map<String, Long> stats() { return service.statsByStatus(); }

    @Operation(summary = "Sales and revenue for a period (FR-38, FR-39)")
    @ApiResponses({
        @ApiResponse(responseCode = "200", description = "Aggregated sales analytics report", content = @Content(mediaType = "application/json", schema = @Schema(implementation = SalesReport.class))),
        @ApiResponse(responseCode = "400", description = "'to' date is before 'from' date", content = @Content(mediaType = "application/json",
                examples = @ExampleObject(value = "{\"status\":400,\"message\":\"'to' must not be before 'from'\"}")))
    })
    @GetMapping("/reports/sales")
    public SalesReport sales(@RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate from,
                             @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate to) { return service.salesReport(from, to); }
}
