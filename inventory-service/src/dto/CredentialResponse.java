package dto;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import entity.InventoryItem;

public record CredentialResponse(
        Long inventoryItemId,
        Long productOptionId,
        String accountCredentials,
        String email,
        String password,
        String twoFactorCodes
) {
    private static final ObjectMapper MAPPER = new ObjectMapper();

    public static CredentialResponse from(InventoryItem item) {
        String raw = item.getAccountCredentials() == null ? "" : item.getAccountCredentials().trim();
        String email = "";
        String password = "";
        String twoFactor = "";

        if (raw.startsWith("{")) {
            try {
                JsonNode node = MAPPER.readTree(raw);
                email = node.path("email").asText("");
                password = node.path("password").asText("");
                twoFactor = node.path("twoFactorCodes").asText("");
            } catch (Exception ignored) {
                email = raw;
            }
        } else if (raw.contains("|")) {
            String[] parts = raw.split("\\|", 3);
            email = parts[0].trim();
            if (parts.length > 1) password = parts[1].trim();
            if (parts.length > 2) twoFactor = parts[2].trim();
        } else if (raw.contains(":")) {
            String[] parts = raw.split(":", 3);
            email = parts[0].trim();
            if (parts.length > 1) password = parts[1].trim();
            if (parts.length > 2) twoFactor = parts[2].trim();
        } else {
            email = raw;
        }

        return new CredentialResponse(item.getId(), item.getProductOptionId(), raw, email, password, twoFactor);
    }
}
