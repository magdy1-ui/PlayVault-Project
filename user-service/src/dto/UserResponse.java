package dto;

import entity.Role;
import entity.User;
import io.swagger.v3.oas.annotations.media.Schema;
import java.time.LocalDateTime;

@Schema(description = "Public user profile representation")
public record UserResponse(
        @Schema(example = "2") Long id,
        @Schema(example = "Mohamed Magdy") String fullName,
        @Schema(example = "mohamed@playvault.com") String email,
        @Schema(example = "01012345678") String phone,
        @Schema(example = "CUSTOMER") Role role,
        @Schema(example = "true") boolean active,
        @Schema(example = "2026-12-04T12:00:00") LocalDateTime createdAt) {
    public static UserResponse from(User u) {
        return new UserResponse(u.getId(), u.getFullName(), u.getEmail(), u.getPhone(), u.getRole(), u.isActive(), u.getCreatedAt());
    }
}
