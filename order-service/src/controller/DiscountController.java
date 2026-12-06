package controller;

import dto.*;
import service.DiscountService;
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
import java.util.List;

@RestController
@RequestMapping("/api/discounts")
@Tag(name = "Discounts", description = "Promotional discount codes and validation")
public class DiscountController {
    private final DiscountService service;
    public DiscountController(DiscountService service) { this.service = service; }

    @Operation(summary = "Check a discount code (any logged-in user, BR-09)")
    @ApiResponses({
        @ApiResponse(responseCode = "200", description = "Discount code is valid", content = @Content(mediaType = "application/json", schema = @Schema(implementation = DiscountResponse.class))),
        @ApiResponse(responseCode = "404", description = "Discount code not found", content = @Content(mediaType = "application/json")),
        @ApiResponse(responseCode = "409", description = "Discount code is inactive or expired", content = @Content(mediaType = "application/json",
                examples = @ExampleObject(value = "{\"status\":409,\"message\":\"Discount code is not valid right now\"}")))
    })
    @GetMapping("/validate/{code}") public DiscountResponse validate(@PathVariable String code) { return service.validateCode(code); }

    @Operation(summary = "List discounts (Admin)")
    @ApiResponse(responseCode = "200", description = "All discount codes", content = @Content(mediaType = "application/json",
            array = @ArraySchema(schema = @Schema(implementation = DiscountResponse.class))))
    @PreAuthorize("hasRole('ADMIN')") @GetMapping public List<DiscountResponse> list() { return service.list(); }

    @Operation(summary = "Create discount (Admin, FR-40)")
    @io.swagger.v3.oas.annotations.parameters.RequestBody(required = true, content = @Content(mediaType = "application/json",
            schema = @Schema(implementation = DiscountRequest.class),
            examples = @ExampleObject(value = "{\"code\":\"WELCOME10\",\"percentage\":10.00,\"startDate\":\"2026-01-01\",\"endDate\":\"2027-12-31\"}")))
    @ApiResponses({
        @ApiResponse(responseCode = "201", description = "Discount created", content = @Content(mediaType = "application/json", schema = @Schema(implementation = DiscountResponse.class))),
        @ApiResponse(responseCode = "400", description = "Invalid percentage or date range", content = @Content(mediaType = "application/json")),
        @ApiResponse(responseCode = "409", description = "Discount code already exists", content = @Content(mediaType = "application/json"))
    })
    @PreAuthorize("hasRole('ADMIN')") @PostMapping @ResponseStatus(HttpStatus.CREATED)
    public DiscountResponse create(@Valid @RequestBody DiscountRequest r) { return service.createDiscount(r); }

    @Operation(summary = "Update discount (Admin)")
    @io.swagger.v3.oas.annotations.parameters.RequestBody(required = true, content = @Content(mediaType = "application/json",
            schema = @Schema(implementation = DiscountRequest.class),
            examples = @ExampleObject(value = "{\"code\":\"WELCOME15\",\"percentage\":15.00,\"startDate\":\"2026-01-01\",\"endDate\":\"2027-12-31\"}")))
    @ApiResponses({
        @ApiResponse(responseCode = "200", description = "Discount updated", content = @Content(mediaType = "application/json", schema = @Schema(implementation = DiscountResponse.class))),
        @ApiResponse(responseCode = "404", description = "Discount not found", content = @Content(mediaType = "application/json")),
        @ApiResponse(responseCode = "409", description = "Discount code already exists", content = @Content(mediaType = "application/json"))
    })
    @PreAuthorize("hasRole('ADMIN')") @PutMapping("/{id}")
    public DiscountResponse update(@PathVariable Long id, @Valid @RequestBody DiscountRequest r) { return service.updateDiscount(id, r); }

    @Operation(summary = "Activate discount (Admin)")
    @ApiResponses({
        @ApiResponse(responseCode = "200", description = "Discount activated", content = @Content(mediaType = "application/json", schema = @Schema(implementation = DiscountResponse.class))),
        @ApiResponse(responseCode = "404", description = "Discount not found", content = @Content(mediaType = "application/json"))
    })
    @PreAuthorize("hasRole('ADMIN')") @PatchMapping("/{id}/activate")
    public DiscountResponse activate(@PathVariable Long id) { return service.setDiscountActive(id, true); }

    @Operation(summary = "Deactivate discount (Admin)")
    @ApiResponses({
        @ApiResponse(responseCode = "200", description = "Discount deactivated", content = @Content(mediaType = "application/json", schema = @Schema(implementation = DiscountResponse.class))),
        @ApiResponse(responseCode = "404", description = "Discount not found", content = @Content(mediaType = "application/json"))
    })
    @PreAuthorize("hasRole('ADMIN')") @PatchMapping("/{id}/deactivate")
    public DiscountResponse deactivate(@PathVariable Long id) { return service.setDiscountActive(id, false); }
}
