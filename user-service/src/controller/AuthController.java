package controller;

import dto.*;
import service.PasswordResetService;
import service.UserService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.ExampleObject;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/auth")
@Tag(name = "Authentication", description = "Public registration, login, and email OTP password recovery")
public class AuthController {
    private final UserService service;
    private final PasswordResetService passwordReset;

    public AuthController(UserService service, PasswordResetService passwordReset) {
        this.service = service;
        this.passwordReset = passwordReset;
    }

    @Operation(summary = "Register a new customer (FR-01)", description = "Creates a new CUSTOMER account with a unique email and 11-digit phone number.")
    @io.swagger.v3.oas.annotations.parameters.RequestBody(required = true, content = @Content(mediaType = "application/json",
            schema = @Schema(implementation = RegisterRequest.class),
            examples = @ExampleObject(name = "CustomerRegistration", value = "{\"fullName\":\"Mohamed Magdy\",\"email\":\"mohamed@playvault.com\",\"phone\":\"01012345678\",\"password\":\"Pass@1234\"}")))
    @ApiResponses({
        @ApiResponse(responseCode = "201", description = "Customer registered", content = @Content(mediaType = "application/json", schema = @Schema(implementation = UserResponse.class),
                examples = @ExampleObject(value = "{\"id\":2,\"fullName\":\"Mohamed Magdy\",\"email\":\"mohamed@playvault.com\",\"phone\":\"01012345678\",\"role\":\"CUSTOMER\",\"active\":true,\"createdAt\":\"2026-12-04T12:00:00\"}"))),
        @ApiResponse(responseCode = "400", description = "Validation failed (invalid email, phone not 11 digits, or short password)", content = @Content(mediaType = "application/json",
                examples = @ExampleObject(value = "{\"status\":400,\"message\":\"Validation failed\",\"errors\":{\"phone\":\"must be exactly 11 digits\"}}"))),
        @ApiResponse(responseCode = "409", description = "Email or phone already registered", content = @Content(mediaType = "application/json",
                examples = @ExampleObject(value = "{\"status\":409,\"message\":\"Email already registered\"}")))
    })
    @PostMapping("/register") @ResponseStatus(HttpStatus.CREATED)
    public UserResponse register(@Valid @RequestBody RegisterRequest r) { return service.register(r); }

    @Operation(summary = "Login with email or phone (FR-02)", description = "Authenticates an active user and issues a signed Bearer JWT.")
    @io.swagger.v3.oas.annotations.parameters.RequestBody(required = true, content = @Content(mediaType = "application/json",
            schema = @Schema(implementation = LoginRequest.class),
            examples = @ExampleObject(name = "LoginWithEmail", value = "{\"identifier\":\"mohamed@playvault.com\",\"password\":\"Pass@1234\"}")))
    @ApiResponses({
        @ApiResponse(responseCode = "200", description = "JWT issued", content = @Content(mediaType = "application/json", schema = @Schema(implementation = AuthResponse.class),
                examples = @ExampleObject(value = "{\"token\":\"eyJhbGciOiJIUzI1NiJ9...\",\"tokenType\":\"Bearer\",\"expiresInSeconds\":3600,\"user\":{\"id\":2,\"fullName\":\"Mohamed Magdy\",\"email\":\"mohamed@playvault.com\",\"phone\":\"01012345678\",\"role\":\"CUSTOMER\",\"active\":true}}"))),
        @ApiResponse(responseCode = "400", description = "Missing identifier or password", content = @Content(mediaType = "application/json",
                examples = @ExampleObject(value = "{\"status\":400,\"message\":\"Validation failed\"}"))),
        @ApiResponse(responseCode = "401", description = "Invalid credentials", content = @Content(mediaType = "application/json",
                examples = @ExampleObject(value = "{\"status\":401,\"message\":\"Invalid credentials\"}"))),
        @ApiResponse(responseCode = "403", description = "Account is deactivated", content = @Content(mediaType = "application/json",
                examples = @ExampleObject(value = "{\"status\":403,\"message\":\"Account is deactivated\"}")))
    })
    @PostMapping("/login")
    public AuthResponse login(@Valid @RequestBody LoginRequest r) { return service.login(r); }

    @Operation(summary = "Request a 6-digit OTP to email for password reset", description = "Generates a time-limited 6-digit OTP and sends it via SMTP to the registered email.")
    @io.swagger.v3.oas.annotations.parameters.RequestBody(required = true, content = @Content(mediaType = "application/json",
            schema = @Schema(implementation = ForgotPasswordRequest.class),
            examples = @ExampleObject(value = "{\"email\":\"mohamed@playvault.com\"}")))
    @ApiResponses({
        @ApiResponse(responseCode = "200", description = "OTP emailed", content = @Content(mediaType = "application/json", schema = @Schema(implementation = OtpResponse.class),
                examples = @ExampleObject(value = "{\"message\":\"OTP sent to mohamed@playvault.com (valid for 10 minutes). Check your inbox.\",\"verified\":false}"))),
        @ApiResponse(responseCode = "403", description = "Account deactivated", content = @Content(mediaType = "application/json",
                examples = @ExampleObject(value = "{\"status\":403,\"message\":\"Account is deactivated\"}"))),
        @ApiResponse(responseCode = "404", description = "No account found with this email", content = @Content(mediaType = "application/json",
                examples = @ExampleObject(value = "{\"status\":404,\"message\":\"No account found with this email\"}")))
    })
    @PostMapping("/forgot-password")
    public OtpResponse forgotPassword(@Valid @RequestBody ForgotPasswordRequest r) { return passwordReset.requestOtp(r); }

    @Operation(summary = "Verify the 6-digit OTP sent to email")
    @io.swagger.v3.oas.annotations.parameters.RequestBody(required = true, content = @Content(mediaType = "application/json",
            schema = @Schema(implementation = VerifyOtpRequest.class),
            examples = @ExampleObject(value = "{\"email\":\"mohamed@playvault.com\",\"otp\":\"482910\"}")))
    @ApiResponses({
        @ApiResponse(responseCode = "200", description = "OTP verified", content = @Content(mediaType = "application/json", schema = @Schema(implementation = OtpResponse.class),
                examples = @ExampleObject(value = "{\"message\":\"OTP verified successfully. You may now set a new password.\",\"verified\":true}"))),
        @ApiResponse(responseCode = "400", description = "OTP expired, already used, or not requested", content = @Content(mediaType = "application/json",
                examples = @ExampleObject(value = "{\"status\":400,\"message\":\"OTP has expired. Please request a new one.\"}"))),
        @ApiResponse(responseCode = "401", description = "Invalid OTP code", content = @Content(mediaType = "application/json",
                examples = @ExampleObject(value = "{\"status\":401,\"message\":\"Invalid OTP code\"}")))
    })
    @PostMapping("/verify-otp")
    public OtpResponse verifyOtp(@Valid @RequestBody VerifyOtpRequest r) { return passwordReset.verifyOtp(r); }

    @Operation(summary = "Change password after OTP verification")
    @io.swagger.v3.oas.annotations.parameters.RequestBody(required = true, content = @Content(mediaType = "application/json",
            schema = @Schema(implementation = ResetPasswordRequest.class),
            examples = @ExampleObject(value = "{\"email\":\"mohamed@playvault.com\",\"otp\":\"482910\",\"newPassword\":\"NewPass@2026\"}")))
    @ApiResponses({
        @ApiResponse(responseCode = "200", description = "Password updated", content = @Content(mediaType = "application/json", schema = @Schema(implementation = OtpResponse.class),
                examples = @ExampleObject(value = "{\"message\":\"Password changed successfully. You can now log in.\",\"verified\":true}"))),
        @ApiResponse(responseCode = "400", description = "Validation failed or OTP expired", content = @Content(mediaType = "application/json",
                examples = @ExampleObject(value = "{\"status\":400,\"message\":\"Validation failed\"}"))),
        @ApiResponse(responseCode = "401", description = "OTP not verified or invalid", content = @Content(mediaType = "application/json",
                examples = @ExampleObject(value = "{\"status\":401,\"message\":\"OTP must be verified first\"}")))
    })
    @PostMapping("/reset-password")
    public OtpResponse resetPassword(@Valid @RequestBody ResetPasswordRequest r) { return passwordReset.resetPassword(r); }
}
