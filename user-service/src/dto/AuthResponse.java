package dto;

import io.swagger.v3.oas.annotations.media.Schema;

@Schema(description = "Authentication response containing signed JWT and user details")
public record AuthResponse(
        @Schema(example = "eyJhbGciOiJIUzI1NiJ9.eyJzdWIiOiIyIiwicm9sZSI6IkNVU1RPTUVSIn0.signature") String token,
        @Schema(example = "Bearer") String tokenType,
        @Schema(example = "3600") long expiresInSeconds,
        UserResponse user) {}
