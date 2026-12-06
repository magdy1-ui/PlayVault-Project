package dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.*;

@Schema(description = "Digital PlayStation account stock item payload")
public record AddItemRequest(
        @Schema(description = "Catalog product option ID", example = "1")
        @NotNull Long productOptionId,
        @Schema(description = "Account credentials JSON or email|password|2fa string", example = "{\"email\":\"psn.user@playvault.com\",\"password\":\"Vault#2026\",\"twoFactorCodes\":\"4829-1034\"}")
        @NotBlank @Size(max = 2000) String accountCredentials) {}
