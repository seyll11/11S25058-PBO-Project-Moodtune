package id.moodtune.web;

import id.moodtune.model.UserAccount;
import id.moodtune.service.AccountService;
import id.moodtune.usecase.PlayHistoryService;
import id.moodtune.web.form.PasswordForm;
import id.moodtune.web.form.ProfileForm;
import jakarta.validation.Valid;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
public class ProfileController {
    private final AccountService accounts;
    private final PlayHistoryService history;

    public ProfileController(AccountService accounts, PlayHistoryService history) {
        this.accounts = accounts;
        this.history = history;
    }

    @GetMapping("/profile")
    public String profile(Authentication authentication, Model model) {
        UserAccount account = current(authentication);
        if (!model.containsAttribute("profileForm")) {
            model.addAttribute("profileForm", new ProfileForm(account));
        }
        if (!model.containsAttribute("passwordForm")) {
            model.addAttribute("passwordForm", new PasswordForm());
        }
        populate(model, account);
        return "profile";
    }

    @PostMapping("/profile")
    public String updateProfile(@Valid @ModelAttribute("profileForm") ProfileForm form, BindingResult result,
                                Authentication authentication, Model model, RedirectAttributes redirect) {
        UserAccount account = current(authentication);
        if (result.hasErrors()) {
            model.addAttribute("passwordForm", new PasswordForm());
            populate(model, account);
            return "profile";
        }
        try {
            accounts.updateProfile(account.getId(), form.getDisplayName(), form.getEmail());
            redirect.addFlashAttribute("notice", "Profil berhasil diperbarui.");
            return "redirect:/profile";
        } catch (IllegalArgumentException exception) {
            result.reject("profile.failed", exception.getMessage());
            model.addAttribute("passwordForm", new PasswordForm());
            populate(model, account);
            return "profile";
        }
    }

    @PostMapping("/profile/password")
    public String changePassword(@Valid @ModelAttribute("passwordForm") PasswordForm form, BindingResult result,
                                 Authentication authentication, Model model, RedirectAttributes redirect) {
        UserAccount account = current(authentication);
        if (result.hasErrors()) {
            model.addAttribute("profileForm", new ProfileForm(account));
            populate(model, account);
            return "profile";
        }
        try {
            accounts.changePassword(account.getId(), form.getCurrentPassword(), form.getNewPassword(),
                    form.getConfirmPassword());
            redirect.addFlashAttribute("notice", "Password berhasil diganti.");
            return "redirect:/profile";
        } catch (IllegalArgumentException exception) {
            result.reject("password.failed", exception.getMessage());
            model.addAttribute("profileForm", new ProfileForm(account));
            populate(model, account);
            return "profile";
        }
    }

    private void populate(Model model, UserAccount account) {
        model.addAttribute("activeTab", "profile");
        model.addAttribute("playCount", history.countForUser(account.getUsername()));
        model.addAttribute("recentPlays", history.recent(account.getUsername(), 5));
    }

    private UserAccount current(Authentication authentication) {
        return accounts.findByUsername(authentication.getName())
                .orElseThrow(() -> new IllegalArgumentException("Akun tidak ditemukan."));
    }
}
