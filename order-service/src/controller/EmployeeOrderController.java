package controller;

import dto.*;
import service.EmployeeOrderService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.media.ArraySchema;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.ExampleObject;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;
import java.util.List;

@RestController
@RequestMapping("/api/employee/orders")
@PreAuthorize("hasRole('EMPLOYEE')")
@Tag(name = "Delivery (Employee)", description = "Employee order pool claiming and digital account fulfillment")
public class EmployeeOrderController {
    private final EmployeeOrderService service;
    public EmployeeOrderController(EmployeeOrderService service) { this.service = service; }
    private Long uid(Authentication a) { return Long.valueOf(a.getName()); }

    @Operation(summary = "Pool of paid orders waiting for an employee (FR-27)")
    @ApiResponse(responseCode = "200", description = "Unclaimed paid orders", content = @Content(mediaType = "application/json",
            array = @ArraySchema(schema = @Schema(implementation = OrderResponse.class))))
    @GetMapping("/pool") public List<OrderResponse> pool() { return service.pool(); }

    @Operation(summary = "Pick an order from the pool (FR-28)")
    @ApiResponses({
        @ApiResponse(responseCode = "200", description = "Order claimed and moved to IN_DELIVERY", content = @Content(mediaType = "application/json", schema = @Schema(implementation = OrderResponse.class))),
        @ApiResponse(responseCode = "404", description = "Order not found", content = @Content(mediaType = "application/json")),
        @ApiResponse(responseCode = "409", description = "Someone else picked it first or order not paid", content = @Content(mediaType = "application/json",
                examples = @ExampleObject(value = "{\"status\":409,\"message\":\"Order is not in the pool (already picked by another employee or not paid)\"}")))
    })
    @PostMapping("/{id}/claim") public OrderResponse claim(Authentication a, @PathVariable Long id) { return service.claimOrder(uid(a), id); }

    @Operation(summary = "Orders I picked and still have to deliver")
    @ApiResponse(responseCode = "200", description = "Active employee deliveries", content = @Content(mediaType = "application/json",
            array = @ArraySchema(schema = @Schema(implementation = OrderResponse.class))))
    @GetMapping("/mine") public List<OrderResponse> mine(Authentication a) { return service.mine(uid(a)); }

    @Operation(summary = "Orders I delivered")
    @ApiResponse(responseCode = "200", description = "Completed employee deliveries", content = @Content(mediaType = "application/json",
            array = @ArraySchema(schema = @Schema(implementation = OrderResponse.class))))
    @GetMapping("/history") public List<OrderResponse> history(Authentication a) { return service.history(uid(a)); }

    @Operation(summary = "Account credentials of an order I picked (BR-05)")
    @ApiResponses({
        @ApiResponse(responseCode = "200", description = "Sold account credentials for fulfillment", content = @Content(mediaType = "application/json",
                array = @ArraySchema(schema = @Schema(implementation = CredentialInfo.class)))),
        @ApiResponse(responseCode = "403", description = "Order was not picked by this employee", content = @Content(mediaType = "application/json",
                examples = @ExampleObject(value = "{\"status\":403,\"message\":\"This order was picked by another employee\"}"))),
        @ApiResponse(responseCode = "409", description = "Order is already delivered", content = @Content(mediaType = "application/json"))
    })
    @GetMapping("/{id}/credentials") public List<CredentialInfo> credentials(Authentication a, @PathVariable Long id) { return service.credentials(uid(a), id); }

    @Operation(summary = "Confirm delivery of an order I picked (FR-29)")
    @ApiResponses({
        @ApiResponse(responseCode = "200", description = "Order marked as DELIVERED", content = @Content(mediaType = "application/json", schema = @Schema(implementation = OrderResponse.class))),
        @ApiResponse(responseCode = "403", description = "Order was not picked by this employee", content = @Content(mediaType = "application/json")),
        @ApiResponse(responseCode = "409", description = "Order is not in IN_DELIVERY status", content = @Content(mediaType = "application/json"))
    })
    @PostMapping("/{id}/deliver") public OrderResponse deliver(Authentication a, @PathVariable Long id) { return service.deliverOrder(uid(a), id); }
}
