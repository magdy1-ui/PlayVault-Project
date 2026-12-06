package controller;

import dto.*;
import entity.InventoryStatus;
import service.InventoryService;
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
import org.springframework.web.bind.annotation.*;
import java.util.*;

@RestController
@RequestMapping("/api/inventory")
@PreAuthorize("hasRole('ADMIN')")
@Tag(name = "Inventory (Admin)", description = "Digital account stock management and status audit history")
public class InventoryController {
    private final InventoryService service;
    public InventoryController(InventoryService service) { this.service = service; }

    @Operation(summary = "Add one digital account to stock (FR-14)")
    @io.swagger.v3.oas.annotations.parameters.RequestBody(required = true, content = @Content(mediaType = "application/json",
            schema = @Schema(implementation = AddItemRequest.class),
            examples = @ExampleObject(value = "{\"productOptionId\":1,\"accountCredentials\":\"{\\\"email\\\":\\\"psn.user@playvault.com\\\",\\\"password\\\":\\\"Vault#2026\\\",\\\"twoFactorCodes\\\":\\\"4829-1034\\\"}\"}")))
    @ApiResponses({
        @ApiResponse(responseCode = "201", description = "Account added to stock", content = @Content(mediaType = "application/json", schema = @Schema(implementation = ItemResponse.class))),
        @ApiResponse(responseCode = "400", description = "Validation failed", content = @Content(mediaType = "application/json")),
        @ApiResponse(responseCode = "403", description = "Admin role required", content = @Content(mediaType = "application/json")),
        @ApiResponse(responseCode = "404", description = "Product option not found in catalog", content = @Content(mediaType = "application/json"))
    })
    @PostMapping @ResponseStatus(HttpStatus.CREATED)
    public ItemResponse add(@Valid @RequestBody AddItemRequest r) { return service.addItem(r); }

    @Operation(summary = "List items, filter by status / product option (credentials are never returned, FR-19)")
    @ApiResponses({
        @ApiResponse(responseCode = "200", description = "Filtered stock items", content = @Content(mediaType = "application/json",
                array = @ArraySchema(schema = @Schema(implementation = ItemResponse.class)))),
        @ApiResponse(responseCode = "403", description = "Admin role required", content = @Content(mediaType = "application/json"))
    })
    @GetMapping
    public List<ItemResponse> list(@RequestParam(required = false) InventoryStatus status,
                                   @RequestParam(required = false) Long productOptionId) { return service.list(status, productOptionId); }

    @Operation(summary = "Counts per status: available / reserved / sold (FR-38)")
    @ApiResponse(responseCode = "200", description = "Stock counts grouped by status", content = @Content(mediaType = "application/json",
            examples = @ExampleObject(value = "{\"AVAILABLE\":12,\"RESERVED\":2,\"SOLD\":18}")))
    @GetMapping("/summary")
    public Map<String, Long> summary() { return service.summary(); }

    @Operation(summary = "Replace credentials of an AVAILABLE item")
    @io.swagger.v3.oas.annotations.parameters.RequestBody(required = true, content = @Content(mediaType = "application/json",
            schema = @Schema(implementation = UpdateItemRequest.class),
            examples = @ExampleObject(value = "{\"accountCredentials\":\"{\\\"email\\\":\\\"psn.new@playvault.com\\\",\\\"password\\\":\\\"NewPass#2026\\\",\\\"twoFactorCodes\\\":\\\"9912-4401\\\"}\"}")))
    @ApiResponses({
        @ApiResponse(responseCode = "200", description = "Credentials updated", content = @Content(mediaType = "application/json", schema = @Schema(implementation = ItemResponse.class))),
        @ApiResponse(responseCode = "404", description = "Inventory item not found", content = @Content(mediaType = "application/json")),
        @ApiResponse(responseCode = "409", description = "Only AVAILABLE items can be edited", content = @Content(mediaType = "application/json",
                examples = @ExampleObject(value = "{\"status\":409,\"message\":\"Only available items can be edited\"}")))
    })
    @PutMapping("/{id}")
    public ItemResponse update(@PathVariable Long id, @Valid @RequestBody UpdateItemRequest r) { return service.updateItem(id, r); }

    @Operation(summary = "Status history of an item (FR-18)")
    @ApiResponses({
        @ApiResponse(responseCode = "200", description = "Chronological status history", content = @Content(mediaType = "application/json",
                array = @ArraySchema(schema = @Schema(implementation = HistoryResponse.class)))),
        @ApiResponse(responseCode = "404", description = "Inventory item not found", content = @Content(mediaType = "application/json"))
    })
    @GetMapping("/{id}/history")
    public List<HistoryResponse> history(@PathVariable Long id) { return service.historyOf(id); }
}
