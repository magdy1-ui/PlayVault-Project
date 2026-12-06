package dto;

public record CredentialInfo(
        Long inventoryItemId,
        Long productOptionId,
        String accountCredentials,
        String email,
        String password,
        String twoFactorCodes
) {}
