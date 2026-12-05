package dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;

@Schema(description = "Payload to verify a 6-digit password reset OTP")
public record VerifyOtpRequest(
        @Schema(description = "Registered account email", example = "mohamed@playvault.com")
        @NotBlank(message = "Email is required") @Email(message = "Invalid email format") String email,
        @Schema(description = "6-digit OTP code received by email", example = "482910")
        @NotBlank(message = "OTP code is required") String otp) {}
