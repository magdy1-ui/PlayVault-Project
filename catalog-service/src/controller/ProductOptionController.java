package controller;

import dto.*;
import service.CatalogService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.ExampleObject;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/product-options")
@Tag(name = "Product options", description = "Game edition lookup, pricing, and visibility")
public class ProductOptionController {
    private final CatalogService service;
    public ProductOptionController(CatalogService service) { this.service = service; }

    @Operation(summary = "Get one option with price and availability (public)")
    @ApiResponses({
        @ApiResponse(responseCode = "200", description = "Product option details", content = @Content(mediaType = "application/json", schema = @Schema(implementation = OptionResponse.class))),
        @ApiResponse(responseCode = "404", description = "Product option not found", content = @Content(mediaType = "application/json"))
    })
    @GetMapping("/{id}")
    public OptionResponse get(@PathVariable Long id) { return service.getOption(id); }

    @Operation(summary = "Change the price (Admin, FR-12)")
    @io.swagger.v3.oas.annotations.parameters.RequestBody(required = true, content = @Content(mediaType = "application/json",
            schema = @Schema(implementation = PriceRequest.class),
            examples = @ExampleObject(value = "{\"price\":1250.00}")))
    @ApiResponses({
        @ApiResponse(responseCode = "200", description = "Price updated", content = @Content(mediaType = "application/json", schema = @Schema(implementation = OptionResponse.class))),
        @ApiResponse(responseCode = "400", description = "Price must be greater than zero", content = @Content(mediaType = "application/json")),
        @ApiResponse(responseCode = "404", description = "Product option not found", content = @Content(mediaType = "application/json"))
    })
    @PreAuthorize("hasRole('ADMIN')")
    @PutMapping("/{id}/price")
    public OptionResponse price(@PathVariable Long id, @Valid @RequestBody PriceRequest r) { return service.changePrice(id, r); }

    @Operation(summary = "Deactivate an option (Admin)")
    @ApiResponses({
        @ApiResponse(responseCode = "200", description = "Option deactivated", content = @Content(mediaType = "application/json", schema = @Schema(implementation = OptionResponse.class))),
        @ApiResponse(responseCode = "404", description = "Product option not found", content = @Content(mediaType = "application/json"))
    })
    @PreAuthorize("hasRole('ADMIN')")
    @PatchMapping("/{id}/deactivate")
    public OptionResponse deactivate(@PathVariable Long id) { return service.setOptionActive(id, false); }

    @Operation(summary = "Activate an option (Admin)")
    @ApiResponses({
        @ApiResponse(responseCode = "200", description = "Option activated", content = @Content(mediaType = "application/json", schema = @Schema(implementation = OptionResponse.class))),
        @ApiResponse(responseCode = "404", description = "Product option not found", content = @Content(mediaType = "application/json"))
    })
    @PreAuthorize("hasRole('ADMIN')")
    @PatchMapping("/{id}/activate")
    public OptionResponse activate(@PathVariable Long id) { return service.setOptionActive(id, true); }
}
