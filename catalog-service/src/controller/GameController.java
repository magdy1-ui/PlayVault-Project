package controller;

import dto.*;
import entity.*;
import service.CatalogService;
import service.GameImageService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.media.ArraySchema;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.ExampleObject;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.CacheControl;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;
import java.util.List;

@RestController
@RequestMapping("/api/games")
@Tag(name = "Games", description = "Storefront game catalog, cover images, and edition options")
public class GameController {
    private final CatalogService service;
    private final GameImageService images;
    public GameController(CatalogService service, GameImageService images) { this.service = service; this.images = images; }

    private boolean isAdmin(Authentication a) {
        return a != null && a.getAuthorities().stream().anyMatch(x -> x.getAuthority().equals("ROLE_ADMIN"));
    }

    @Operation(summary = "Search / filter active games (public, FR-06, FR-08)")
    @ApiResponse(responseCode = "200", description = "Matching active games with active options", content = @Content(mediaType = "application/json",
            array = @ArraySchema(schema = @Schema(implementation = GameResponse.class))))
    @GetMapping
    public List<GameResponse> search(@RequestParam(required = false) String search,
                                     @RequestParam(required = false) Long categoryId,
                                     @RequestParam(required = false) Platform platform,
                                     @RequestParam(required = false) AccountType accountType) {
        return service.search(search, categoryId, platform, accountType, true);
    }

    @Operation(summary = "All games including inactive (Admin)")
    @ApiResponses({
        @ApiResponse(responseCode = "200", description = "Complete game list for Admin management", content = @Content(mediaType = "application/json",
                array = @ArraySchema(schema = @Schema(implementation = GameResponse.class)))),
        @ApiResponse(responseCode = "403", description = "Admin role required", content = @Content(mediaType = "application/json"))
    })
    @PreAuthorize("hasRole('ADMIN')")
    @GetMapping("/manage")
    public List<GameResponse> manage() { return service.search(null, null, null, null, false); }

    @Operation(summary = "Game details with purchasing options (public, FR-07)")
    @ApiResponses({
        @ApiResponse(responseCode = "200", description = "Game details", content = @Content(mediaType = "application/json", schema = @Schema(implementation = GameResponse.class))),
        @ApiResponse(responseCode = "404", description = "Game not found or inactive", content = @Content(mediaType = "application/json",
                examples = @ExampleObject(value = "{\"status\":404,\"message\":\"Game not found\"}")))
    })
    @GetMapping("/{id}")
    public GameResponse get(@PathVariable Long id, Authentication auth) { return service.getGame(id, !isAdmin(auth)); }

    @Operation(summary = "Add a game (Admin, FR-09)")
    @io.swagger.v3.oas.annotations.parameters.RequestBody(required = true, content = @Content(mediaType = "application/json",
            schema = @Schema(implementation = GameRequest.class),
            examples = @ExampleObject(value = "{\"name\":\"God of War Ragnarok\",\"description\":\"Norse action adventure\",\"categoryId\":1,\"compatibility\":\"BOTH\"}")))
    @ApiResponses({
        @ApiResponse(responseCode = "201", description = "Game created", content = @Content(mediaType = "application/json", schema = @Schema(implementation = GameResponse.class))),
        @ApiResponse(responseCode = "400", description = "Validation failed", content = @Content(mediaType = "application/json")),
        @ApiResponse(responseCode = "403", description = "Admin role required", content = @Content(mediaType = "application/json")),
        @ApiResponse(responseCode = "404", description = "Category not found", content = @Content(mediaType = "application/json"))
    })
    @PreAuthorize("hasRole('ADMIN')")
    @PostMapping @ResponseStatus(HttpStatus.CREATED)
    public GameResponse create(@Valid @RequestBody GameRequest r) { return service.createGame(r); }

    @Operation(summary = "Update a game (Admin)")
    @io.swagger.v3.oas.annotations.parameters.RequestBody(required = true, content = @Content(mediaType = "application/json",
            schema = @Schema(implementation = GameRequest.class),
            examples = @ExampleObject(value = "{\"name\":\"God of War Ragnarok - Deluxe\",\"description\":\"Updated description\",\"categoryId\":1,\"compatibility\":\"PS5\"}")))
    @ApiResponses({
        @ApiResponse(responseCode = "200", description = "Game updated", content = @Content(mediaType = "application/json", schema = @Schema(implementation = GameResponse.class))),
        @ApiResponse(responseCode = "404", description = "Game or category not found", content = @Content(mediaType = "application/json"))
    })
    @PreAuthorize("hasRole('ADMIN')")
    @PutMapping("/{id}")
    public GameResponse update(@PathVariable Long id, @Valid @RequestBody GameRequest r) { return service.updateGame(id, r); }

    @Operation(summary = "Hide a game from the public catalog; history is kept (Admin, BR-14)")
    @ApiResponses({
        @ApiResponse(responseCode = "200", description = "Game deactivated", content = @Content(mediaType = "application/json", schema = @Schema(implementation = GameResponse.class))),
        @ApiResponse(responseCode = "404", description = "Game not found", content = @Content(mediaType = "application/json"))
    })
    @PreAuthorize("hasRole('ADMIN')")
    @PatchMapping("/{id}/deactivate")
    public GameResponse deactivate(@PathVariable Long id) { return service.setGameActive(id, false); }

    @Operation(summary = "Show a game again (Admin)")
    @ApiResponses({
        @ApiResponse(responseCode = "200", description = "Game activated", content = @Content(mediaType = "application/json", schema = @Schema(implementation = GameResponse.class))),
        @ApiResponse(responseCode = "404", description = "Game not found", content = @Content(mediaType = "application/json"))
    })
    @PreAuthorize("hasRole('ADMIN')")
    @PatchMapping("/{id}/activate")
    public GameResponse activate(@PathVariable Long id) { return service.setGameActive(id, true); }

    @Operation(summary = "Add a platform/account-type option with a price (Admin, FR-12)")
    @io.swagger.v3.oas.annotations.parameters.RequestBody(required = true, content = @Content(mediaType = "application/json",
            schema = @Schema(implementation = OptionRequest.class),
            examples = @ExampleObject(value = "{\"platform\":\"PS5\",\"accountType\":\"PRIMARY\",\"price\":1400.00}")))
    @ApiResponses({
        @ApiResponse(responseCode = "201", description = "Option added", content = @Content(mediaType = "application/json", schema = @Schema(implementation = OptionResponse.class))),
        @ApiResponse(responseCode = "400", description = "Platform incompatible with game or invalid price", content = @Content(mediaType = "application/json")),
        @ApiResponse(responseCode = "404", description = "Game not found", content = @Content(mediaType = "application/json")),
        @ApiResponse(responseCode = "409", description = "Duplicate platform/accountType option", content = @Content(mediaType = "application/json"))
    })
    @PreAuthorize("hasRole('ADMIN')")
    @PostMapping("/{gameId}/options") @ResponseStatus(HttpStatus.CREATED)
    public OptionResponse addOption(@PathVariable Long gameId, @Valid @RequestBody OptionRequest r) { return service.addOption(gameId, r); }

    @Operation(summary = "Upload / replace the cover image of a game (Admin; PNG, JPG, WEBP or GIF, max 3 MB)")
    @ApiResponses({
        @ApiResponse(responseCode = "200", description = "Cover image stored", content = @Content(mediaType = "application/json", schema = @Schema(implementation = GameResponse.class))),
        @ApiResponse(responseCode = "400", description = "Unsupported file type or file exceeds 3 MB", content = @Content(mediaType = "application/json")),
        @ApiResponse(responseCode = "404", description = "Game not found", content = @Content(mediaType = "application/json"))
    })
    @PreAuthorize("hasRole('ADMIN')")
    @PostMapping(value = "/{id}/image", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public GameResponse uploadImage(@PathVariable Long id, @RequestParam("file") MultipartFile file) {
        images.setImage(id, file);
        return service.getGame(id, false);
    }

    @Operation(summary = "Cover image of a game (public)")
    @ApiResponses({
        @ApiResponse(responseCode = "200", description = "Binary image stream"),
        @ApiResponse(responseCode = "404", description = "Game has no image", content = @Content(mediaType = "application/json"))
    })
    @GetMapping("/{id}/image")
    public ResponseEntity<byte[]> image(@PathVariable Long id) {
        GameImage i = images.getImage(id);
        return ResponseEntity.ok().contentType(MediaType.parseMediaType(i.getContentType()))
                .cacheControl(CacheControl.noCache()).body(i.getData());
    }
}
