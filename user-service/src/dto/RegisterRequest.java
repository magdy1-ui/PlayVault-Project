package dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.*;

@Schema(description = "Registration payload for a new customer or employee account")
public record RegisterRequest(
        @Schema(description = "Full name of the user", example = "Mohamed Magdy")
        @NotBlank @Size(max = 100) String fullName,
        @Schema(description = "Unique email address", example = "mohamed@playvault.com")
        @NotBlank @Email @Size(max = 150) String email,
        @Schema(description = "11-digit Egyptian mobile number", example = "01012345678")
        @NotBlank @Pattern(regexp = "^[0-9]{11}$", message = "must be exactly 11 digits") String phone,
        @Schema(description = "Account password (minimum 6 characters)", example = "Pass@1234")
        @NotBlank @Size(min = 6, max = 72, message = "must be at least 6 characters") String password) {}
