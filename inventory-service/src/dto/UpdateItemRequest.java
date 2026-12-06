package dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.*;

@Schema(description = "Replacement credentials for an AVAILABLE inventory item")
public record UpdateItemRequest(
        @Schema(description = "Updated account credentials", example = "{\"email\":\"psn.updated@playvault.com\",\"password\":\"NewVault#2026\",\"twoFactorCodes\":\"9912-4401\"}")
        @NotBlank @Size(max = 2000) String accountCredentials) {}
