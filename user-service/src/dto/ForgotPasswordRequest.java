package dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;

@Schema(description = "Request payload to send a 6-digit password reset OTP via email")
public record ForgotPasswordRequest(
        @Schema(description = "Registered account email", example = "mohamed@playvault.com")
        @NotBlank(message = "Email is required") @Email(message = "Invalid email format") String email) {}
