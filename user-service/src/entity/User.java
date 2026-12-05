package entity;

import jakarta.persistence.*;
import java.time.LocalDateTime;

@Entity
@Table(name = "users")
public class User {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    @Column(name = "full_name", nullable = false, length = 100)
    private String fullName;
    @Column(nullable = false, unique = true, length = 150)
    private String email;
    @Column(nullable = false, unique = true, length = 20)
    private String phone;
    @Column(name = "password_hash", nullable = false)
    private String passwordHash;
    @Enumerated(EnumType.STRING) @Column(nullable = false, length = 20)
    private Role role;
    @Column(nullable = false)
    private boolean active = true;
    @Column(name = "created_at", nullable = false, updatable = false)
    private LocalDateTime createdAt = LocalDateTime.now();

    protected User() {}
    public User(String fullName, String email, String phone, String passwordHash, Role role) {
        this.fullName = fullName; this.email = email; this.phone = phone;
        this.passwordHash = passwordHash; this.role = role;
    }

    public void updateProfile(String fullName, String phone) { this.fullName = fullName; this.phone = phone; }
    public void updateDetails(String fullName, String email, String phone) { this.fullName = fullName; this.email = email; this.phone = phone; }
    public void changePassword(String passwordHash) { this.passwordHash = passwordHash; }
    public void activate() { this.active = true; }
    public void deactivate() { this.active = false; }
    public boolean isActive() { return active; }

    public Long getId() { return id; }
    public String getFullName() { return fullName; }
    public String getEmail() { return email; }
    public String getPhone() { return phone; }
    public String getPasswordHash() { return passwordHash; }
    public Role getRole() { return role; }
    public LocalDateTime getCreatedAt() { return createdAt; }
}
