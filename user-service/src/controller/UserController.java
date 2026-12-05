package controller;

import dto.*;
import entity.Role;
import service.UserService;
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

import java.util.List;

@RestController
@RequestMapping("/api/users")
@Tag(name = "Users", description = "Self-service profile endpoints and Admin user/employee management")
public class UserController {
    private final UserService service;
    public UserController(UserService service) { this.service = service; }

    @Operation(summary = "View my profile (FR-03)")
    @ApiResponses({
        @ApiResponse(responseCode = "200", description = "Authenticated user profile", content = @Content(mediaType = "application/json", schema = @Schema(implementation = UserResponse.class),
                examples = @ExampleObject(value = "{\"id\":2,\"fullName\":\"Mohamed Magdy\",\"email\":\"mohamed@playvault.com\",\"phone\":\"01012345678\",\"role\":\"CUSTOMER\",\"active\":true}"))),
        @ApiResponse(responseCode = "401", description = "Missing or invalid JWT", content = @Content(mediaType = "application/json",
                examples = @ExampleObject(value = "{\"status\":401,\"message\":\"Missing token\"}")))
    })
    @GetMapping("/me")
    public UserResponse me(Authentication a) { return service.get(Long.valueOf(a.getName())); }

    @Operation(summary = "Update my profile (FR-03)")
    @io.swagger.v3.oas.annotations.parameters.RequestBody(required = true, content = @Content(mediaType = "application/json",
            schema = @Schema(implementation = UpdateProfileRequest.class),
            examples = @ExampleObject(value = "{\"fullName\":\"Mohamed Magdy\",\"phone\":\"01098765432\"}")))
    @ApiResponses({
        @ApiResponse(responseCode = "200", description = "Profile updated", content = @Content(mediaType = "application/json", schema = @Schema(implementation = UserResponse.class))),
        @ApiResponse(responseCode = "400", description = "Invalid name or phone (must be 11 digits)", content = @Content(mediaType = "application/json",
                examples = @ExampleObject(value = "{\"status\":400,\"message\":\"Validation failed\",\"errors\":{\"phone\":\"must be exactly 11 digits\"}}"))),
        @ApiResponse(responseCode = "409", description = "Phone already registered to another user", content = @Content(mediaType = "application/json",
                examples = @ExampleObject(value = "{\"status\":409,\"message\":\"Phone already registered\"}")))
    })
    @PutMapping("/me")
    public UserResponse updateMe(Authentication a, @Valid @RequestBody UpdateProfileRequest r) {
        return service.updateProfile(Long.valueOf(a.getName()), r);
    }

    @Operation(summary = "List users, optionally by role (Admin only, FR-05)")
    @ApiResponses({
        @ApiResponse(responseCode = "200", description = "List of users", content = @Content(mediaType = "application/json", array = @ArraySchema(schema = @Schema(implementation = UserResponse.class)))),
        @ApiResponse(responseCode = "403", description = "Admin role required", content = @Content(mediaType = "application/json",
                examples = @ExampleObject(value = "{\"status\":403,\"message\":\"Access denied\"}")))
    })
    @PreAuthorize("hasRole('ADMIN')")
    @GetMapping
    public List<UserResponse> list(@RequestParam(required = false) Role role) { return service.list(role); }

    @Operation(summary = "Get a user by ID (Admin only)")
    @ApiResponses({
        @ApiResponse(responseCode = "200", description = "User details", content = @Content(mediaType = "application/json", schema = @Schema(implementation = UserResponse.class))),
        @ApiResponse(responseCode = "403", description = "Admin role required", content = @Content(mediaType = "application/json")),
        @ApiResponse(responseCode = "404", description = "User not found", content = @Content(mediaType = "application/json",
                examples = @ExampleObject(value = "{\"status\":404,\"message\":\"User not found\"}")))
    })
    @PreAuthorize("hasRole('ADMIN')")
    @GetMapping("/{id}")
    public UserResponse get(@PathVariable Long id) { return service.get(id); }

    @Operation(summary = "Update a user's name, email, or phone (Admin only, FR-05)")
    @io.swagger.v3.oas.annotations.parameters.RequestBody(required = true, content = @Content(mediaType = "application/json",
            schema = @Schema(implementation = AdminUpdateUserRequest.class),
            examples = @ExampleObject(value = "{\"fullName\":\"Ahmed Hassan\",\"email\":\"ahmed@playvault.com\",\"phone\":\"01122334455\"}")))
    @ApiResponses({
        @ApiResponse(responseCode = "200", description = "User updated", content = @Content(mediaType = "application/json", schema = @Schema(implementation = UserResponse.class))),
        @ApiResponse(responseCode = "400", description = "Validation failed", content = @Content(mediaType = "application/json")),
        @ApiResponse(responseCode = "404", description = "User not found", content = @Content(mediaType = "application/json")),
        @ApiResponse(responseCode = "409", description = "Email or phone conflict", content = @Content(mediaType = "application/json"))
    })
    @PreAuthorize("hasRole('ADMIN')")
    @PutMapping("/{id}")
    public UserResponse updateUser(@PathVariable Long id, @Valid @RequestBody AdminUpdateUserRequest r) {
        return service.updateUserByAdmin(id, r);
    }

    @Operation(summary = "Create an employee account (Admin only, FR-05)")
    @io.swagger.v3.oas.annotations.parameters.RequestBody(required = true, content = @Content(mediaType = "application/json",
            schema = @Schema(implementation = RegisterRequest.class),
            examples = @ExampleObject(value = "{\"fullName\":\"Delivery Agent\",\"email\":\"employee1@playvault.com\",\"phone\":\"01022222222\",\"password\":\"Pass@1234\"}")))
    @ApiResponses({
        @ApiResponse(responseCode = "201", description = "Employee created", content = @Content(mediaType = "application/json", schema = @Schema(implementation = UserResponse.class))),
        @ApiResponse(responseCode = "400", description = "Validation failed", content = @Content(mediaType = "application/json")),
        @ApiResponse(responseCode = "403", description = "Admin role required", content = @Content(mediaType = "application/json")),
        @ApiResponse(responseCode = "409", description = "Email or phone already registered", content = @Content(mediaType = "application/json"))
    })
    @PreAuthorize("hasRole('ADMIN')")
    @PostMapping("/employees") @ResponseStatus(HttpStatus.CREATED)
    public UserResponse createEmployee(@Valid @RequestBody RegisterRequest r) { return service.createEmployee(r); }

    @Operation(summary = "Activate a user account (Admin only)")
    @ApiResponses({
        @ApiResponse(responseCode = "200", description = "User activated", content = @Content(mediaType = "application/json", schema = @Schema(implementation = UserResponse.class))),
        @ApiResponse(responseCode = "403", description = "Admin role required", content = @Content(mediaType = "application/json")),
        @ApiResponse(responseCode = "404", description = "User not found", content = @Content(mediaType = "application/json"))
    })
    @PreAuthorize("hasRole('ADMIN')")
    @PatchMapping("/{id}/activate")
    public UserResponse activate(@PathVariable Long id, Authentication a) {
        return service.setActive(id, true, Long.valueOf(a.getName()));
    }

    @Operation(summary = "Deactivate a user account (Admin only)")
    @ApiResponses({
        @ApiResponse(responseCode = "200", description = "User deactivated", content = @Content(mediaType = "application/json", schema = @Schema(implementation = UserResponse.class))),
        @ApiResponse(responseCode = "403", description = "Admin role required", content = @Content(mediaType = "application/json")),
        @ApiResponse(responseCode = "404", description = "User not found", content = @Content(mediaType = "application/json")),
        @ApiResponse(responseCode = "409", description = "Admins cannot deactivate their own account", content = @Content(mediaType = "application/json",
                examples = @ExampleObject(value = "{\"status\":409,\"message\":\"Admins cannot deactivate their own account\"}")))
    })
    @PreAuthorize("hasRole('ADMIN')")
    @PatchMapping("/{id}/deactivate")
    public UserResponse deactivate(@PathVariable Long id, Authentication a) {
        return service.setActive(id, false, Long.valueOf(a.getName()));
    }
}
