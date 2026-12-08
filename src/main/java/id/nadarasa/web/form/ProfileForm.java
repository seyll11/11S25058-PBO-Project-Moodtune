package id.nadarasa.web.form;

import id.nadarasa.model.UserAccount;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public class ProfileForm {
    @NotBlank(message = "Nama tampilan wajib diisi.")
    @Size(max = 80, message = "Nama tampilan maksimal 80 karakter.")
    private String displayName;

    @Email(message = "Format email tidak valid.")
    @Size(max = 160, message = "Email maksimal 160 karakter.")
    private String email;

    public ProfileForm() {
    }

    public ProfileForm(UserAccount account) {
        this.displayName = account.getDisplayName();
        this.email = account.getEmail();
    }

    public String getDisplayName() { return displayName; }
    public void setDisplayName(String displayName) { this.displayName = displayName; }
    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }
}
