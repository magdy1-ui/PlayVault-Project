package dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;

@Schema(description = "Login credentials accepting either email or 11-digit phone number")
public record LoginRequest(
        @Schema(description = "Registered email or 11-digit phone number", example = "mohamed@playvault.com")
        @NotBlank String identifier,
        @Schema(description = "Account password", example = "Pass@1234")
        @NotBlank String password) {}
