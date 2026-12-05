package id.moodtune.web.form;

import id.moodtune.model.UserRole;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

public class UserCreateForm {
    @NotBlank(message = "Username wajib diisi.")
    @Pattern(regexp = "[a-zA-Z0-9._-]{3,40}",
            message = "Username 3-40 karakter, hanya huruf, angka, titik, garis bawah, atau tanda hubung.")
    private String username;

    @NotBlank(message = "Nama tampilan wajib diisi.")
    @Size(max = 80, message = "Nama tampilan maksimal 80 karakter.")
    private String displayName;

    @Email(message = "Format email tidak valid.")
    @Size(max = 160, message = "Email maksimal 160 karakter.")
    private String email;

    @NotBlank(message = "Password wajib diisi.")
    @Size(min = 8, max = 72, message = "Password harus 8-72 karakter.")
    private String password;

    @NotBlank(message = "Konfirmasi password wajib diisi.")
    private String confirmPassword;

    private UserRole role = UserRole.USER;

    public String getUsername() { return username; }
    public void setUsername(String username) { this.username = username; }
    public String getDisplayName() { return displayName; }
    public void setDisplayName(String displayName) { this.displayName = displayName; }
    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }
    public String getPassword() { return password; }
    public void setPassword(String password) { this.password = password; }
    public String getConfirmPassword() { return confirmPassword; }
    public void setConfirmPassword(String confirmPassword) { this.confirmPassword = confirmPassword; }
    public UserRole getRole() { return role; }
    public void setRole(UserRole role) { this.role = role; }
}
