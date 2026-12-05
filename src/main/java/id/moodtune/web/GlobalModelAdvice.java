package id.moodtune.web;

import id.moodtune.model.UserAccount;
import id.moodtune.service.AccountService;
import org.springframework.security.authentication.AnonymousAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ModelAttribute;

/**
 * Menyediakan data pengguna aktif untuk seluruh halaman sehingga layout
 * sidebar dan header selalu konsisten.
 */
@ControllerAdvice
public class GlobalModelAdvice {
    private final AccountService accounts;

    public GlobalModelAdvice(AccountService accounts) {
        this.accounts = accounts;
    }

    @ModelAttribute
    public void addCurrentUser(Model model, Authentication authentication) {
        model.addAttribute("currentYear", java.time.Year.now().getValue());
        if (authentication == null || !authentication.isAuthenticated()
                || authentication instanceof AnonymousAuthenticationToken) {
            model.addAttribute("isAdmin", false);
            return;
        }
        accounts.findByUsername(authentication.getName()).ifPresent(account -> {
            model.addAttribute("currentUser", account);
            model.addAttribute("isAdmin", account.isAdmin());
        });
    }
}
