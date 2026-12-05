package dto;

import entity.User;

public record UserContactResponse(Long id, String fullName, String email, String phone) {
    public static UserContactResponse from(User u) {
        return new UserContactResponse(u.getId(), u.getFullName(), u.getEmail(), u.getPhone());
    }
}
