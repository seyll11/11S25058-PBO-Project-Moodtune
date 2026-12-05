package id.moodtune.adapter.persistence.entity;

import id.moodtune.model.UserRole;
import jakarta.persistence.*;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

import java.time.LocalDateTime;

@Entity
@Table(name = "moodtune_users",
        uniqueConstraints = @UniqueConstraint(name = "uk_moodtune_users_username", columnNames = "username"))
public class UserEntity {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @NotBlank
    @Size(max = 40)
    @Column(nullable = false, length = 40)
    private String username;

    @NotBlank
    @Column(name = "password_hash", nullable = false, length = 100)
    private String passwordHash;

    @Size(max = 80)
    @Column(name = "display_name", nullable = false, length = 80)
    private String displayName;

    @Email
    @Size(max = 160)
    @Column(length = 160)
    private String email;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private UserRole role = UserRole.USER;

    @Column(nullable = false)
    private boolean active = true;

    @Column(name = "avatar_variant", nullable = false, length = 20)
    private String avatarVariant = "violet";

    @Column(name = "created_at", nullable = false)
    private LocalDateTime createdAt = LocalDateTime.now();

    @Column(name = "last_login_at")
    private LocalDateTime lastLoginAt;

    protected UserEntity() {
    }

    public static UserEntity create(String username) {
        UserEntity entity = new UserEntity();
        entity.username = username;
        return entity;
    }

    public void update(String passwordHash, String displayName, String email, UserRole role,
                       boolean active, String avatarVariant) {
        this.passwordHash = passwordHash;
        this.displayName = displayName;
        this.email = email;
        this.role = role == null ? UserRole.USER : role;
        this.active = active;
        this.avatarVariant = avatarVariant == null ? "violet" : avatarVariant;
    }

    public void updateProfile(String displayName, String email) {
        this.displayName = displayName;
        this.email = email;
    }

    public void changePassword(String passwordHash) {
        this.passwordHash = passwordHash;
    }

    public void recordLogin(LocalDateTime moment) {
        this.lastLoginAt = moment;
    }

    public Long getId() { return id; }
    public String getUsername() { return username; }
    public String getPasswordHash() { return passwordHash; }
    public String getDisplayName() { return displayName; }
    public String getEmail() { return email; }
    public UserRole getRole() { return role; }
    public boolean isActive() { return active; }
    public String getAvatarVariant() { return avatarVariant; }
    public LocalDateTime getCreatedAt() { return createdAt; }
    public LocalDateTime getLastLoginAt() { return lastLoginAt; }
}
