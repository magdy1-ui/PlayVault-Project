package dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.*;

@Schema(description = "Self-service profile update payload")
public record UpdateProfileRequest(
        @Schema(description = "Updated full name", example = "Mohamed Magdy")
        @NotBlank @Size(max = 100) String fullName,
        @Schema(description = "Updated 11-digit mobile number", example = "01098765432")
        @NotBlank @Pattern(regexp = "^[0-9]{11}$", message = "must be exactly 11 digits") String phone) {}
