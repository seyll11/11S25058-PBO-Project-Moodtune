package id.moodtune.web.form;

import id.moodtune.model.UserAccount;
import id.moodtune.model.UserRole;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public class UserEditForm {
    @NotBlank(message = "Nama tampilan wajib diisi.")
    @Size(max = 80, message = "Nama tampilan maksimal 80 karakter.")
    private String displayName;

    @Email(message = "Format email tidak valid.")
    @Size(max = 160, message = "Email maksimal 160 karakter.")
    private String email;

    private UserRole role = UserRole.USER;

    private boolean active = true;

    @Size(max = 72, message = "Password maksimal 72 karakter.")
    private String newPassword;

    private String confirmPassword;

    public UserEditForm() {
    }

    public UserEditForm(UserAccount account) {
        this.displayName = account.getDisplayName();
        this.email = account.getEmail();
        this.role = account.getRole();
        this.active = account.isActive();
    }

    public String getDisplayName() { return displayName; }
    public void setDisplayName(String displayName) { this.displayName = displayName; }
    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }
    public UserRole getRole() { return role; }
    public void setRole(UserRole role) { this.role = role; }
    public boolean isActive() { return active; }
    public void setActive(boolean active) { this.active = active; }
    public String getNewPassword() { return newPassword; }
    public void setNewPassword(String newPassword) { this.newPassword = newPassword; }
    public String getConfirmPassword() { return confirmPassword; }
    public void setConfirmPassword(String confirmPassword) { this.confirmPassword = confirmPassword; }
}
