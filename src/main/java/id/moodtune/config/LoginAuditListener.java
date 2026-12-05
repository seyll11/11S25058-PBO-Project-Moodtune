package id.moodtune.config;

import id.moodtune.service.AccountService;
import org.springframework.context.event.EventListener;
import org.springframework.security.authentication.event.AuthenticationSuccessEvent;
import org.springframework.stereotype.Component;

/**
 * Mencatat waktu login terakhir untuk statistik aktivitas pengguna.
 */
@Component
public class LoginAuditListener {
    private final AccountService accounts;

    public LoginAuditListener(AccountService accounts) {
        this.accounts = accounts;
    }

    @EventListener
    public void onAuthenticationSuccess(AuthenticationSuccessEvent event) {
        accounts.recordLogin(event.getAuthentication().getName());
    }
}
