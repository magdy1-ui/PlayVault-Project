package dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

@Schema(description = "Payload to set a new password after OTP verification")
public record ResetPasswordRequest(
        @Schema(description = "Registered account email", example = "mohamed@playvault.com")
        @NotBlank(message = "Email is required") @Email(message = "Invalid email format") String email,
        @Schema(description = "Verified 6-digit OTP code", example = "482910")
        @NotBlank(message = "OTP code is required") String otp,
        @Schema(description = "New account password (minimum 6 characters)", example = "NewPass@2026")
        @NotBlank(message = "New password is required") @Size(min = 6, max = 100, message = "Password must be at least 6 characters") String newPassword) {}
