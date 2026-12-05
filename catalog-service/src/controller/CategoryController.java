package controller;

import dto.*;
import service.CatalogService;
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
@RequestMapping("/api/categories")
@Tag(name = "Categories", description = "Game genre categories")
public class CategoryController {
    private final CatalogService service;
    public CategoryController(CatalogService service) { this.service = service; }

    @Operation(summary = "List categories (public)")
    @ApiResponse(responseCode = "200", description = "All categories", content = @Content(mediaType = "application/json",
            array = @ArraySchema(schema = @Schema(implementation = CategoryResponse.class)),
            examples = @ExampleObject(value = "[{\"id\":1,\"name\":\"Action & Adventure\",\"description\":\"Story-driven PS4 and PS5 action games\"}]")))
    @GetMapping public List<CategoryResponse> list() { return service.listCategories(); }

    @Operation(summary = "Create category (Admin, FR-10)")
    @io.swagger.v3.oas.annotations.parameters.RequestBody(required = true, content = @Content(mediaType = "application/json",
            schema = @Schema(implementation = CategoryRequest.class),
            examples = @ExampleObject(value = "{\"name\":\"Action & Adventure\",\"description\":\"Story-driven PS4 and PS5 action games\"}")))
    @ApiResponses({
        @ApiResponse(responseCode = "201", description = "Category created", content = @Content(mediaType = "application/json", schema = @Schema(implementation = CategoryResponse.class))),
        @ApiResponse(responseCode = "400", description = "Validation failed", content = @Content(mediaType = "application/json")),
        @ApiResponse(responseCode = "403", description = "Admin role required", content = @Content(mediaType = "application/json")),
        @ApiResponse(responseCode = "409", description = "Category name already exists", content = @Content(mediaType = "application/json",
                examples = @ExampleObject(value = "{\"status\":409,\"message\":\"Category name already exists\"}")))
    })
    @PreAuthorize("hasRole('ADMIN')")
    @PostMapping @ResponseStatus(HttpStatus.CREATED)
    public CategoryResponse create(@Valid @RequestBody CategoryRequest r) { return service.createCategory(r); }

    @Operation(summary = "Update category (Admin)")
    @io.swagger.v3.oas.annotations.parameters.RequestBody(required = true, content = @Content(mediaType = "application/json",
            schema = @Schema(implementation = CategoryRequest.class),
            examples = @ExampleObject(value = "{\"name\":\"RPG & Open World\",\"description\":\"Large open-world PlayStation titles\"}")))
    @ApiResponses({
        @ApiResponse(responseCode = "200", description = "Category updated", content = @Content(mediaType = "application/json", schema = @Schema(implementation = CategoryResponse.class))),
        @ApiResponse(responseCode = "404", description = "Category not found", content = @Content(mediaType = "application/json")),
        @ApiResponse(responseCode = "409", description = "Category name already exists", content = @Content(mediaType = "application/json"))
    })
    @PreAuthorize("hasRole('ADMIN')")
    @PutMapping("/{id}")
    public CategoryResponse update(@PathVariable Long id, @Valid @RequestBody CategoryRequest r) { return service.updateCategory(id, r); }

    @Operation(summary = "Delete an empty category (Admin); 409 if it still has games")
    @ApiResponses({
        @ApiResponse(responseCode = "204", description = "Category deleted"),
        @ApiResponse(responseCode = "404", description = "Category not found", content = @Content(mediaType = "application/json")),
        @ApiResponse(responseCode = "409", description = "Category still has games", content = @Content(mediaType = "application/json",
                examples = @ExampleObject(value = "{\"status\":409,\"message\":\"Category still has games\"}")))
    })
    @PreAuthorize("hasRole('ADMIN')")
    @DeleteMapping("/{id}") @ResponseStatus(HttpStatus.NO_CONTENT)
    public void delete(@PathVariable Long id) { service.deleteCategory(id); }
}
