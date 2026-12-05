package dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.*;

@Schema(description = "Admin payload to update any user's full name, email, or 11-digit phone")
public record AdminUpdateUserRequest(
        @Schema(description = "Updated full name", example = "Ahmed Hassan")
        @NotBlank @Size(max = 100) String fullName,
        @Schema(description = "Updated email address", example = "ahmed@playvault.com")
        @NotBlank @Email @Size(max = 150) String email,
        @Schema(description = "Updated 11-digit phone number", example = "01122334455")
        @NotBlank @Pattern(regexp = "^[0-9]{11}$", message = "must be exactly 11 digits") String phone) {}
