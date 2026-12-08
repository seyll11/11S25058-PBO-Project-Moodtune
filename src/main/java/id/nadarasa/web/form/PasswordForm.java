package id.nadarasa.web.form;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public class PasswordForm {
    @NotBlank(message = "Password saat ini wajib diisi.")
    private String currentPassword;

    @NotBlank(message = "Password baru wajib diisi.")
    @Size(min = 8, max = 72, message = "Password baru harus 8-72 karakter.")
    private String newPassword;

    @NotBlank(message = "Konfirmasi password wajib diisi.")
    private String confirmPassword;

    public String getCurrentPassword() { return currentPassword; }
    public void setCurrentPassword(String currentPassword) { this.currentPassword = currentPassword; }
    public String getNewPassword() { return newPassword; }
    public void setNewPassword(String newPassword) { this.newPassword = newPassword; }
    public String getConfirmPassword() { return confirmPassword; }
    public void setConfirmPassword(String confirmPassword) { this.confirmPassword = confirmPassword; }
}
