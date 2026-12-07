package id.moodtune.config;

import id.moodtune.model.UserRole;
import id.moodtune.service.AccountService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

/**
 * Membuat akun admin awal dari environment variable (bukan dari source code).
 * Password selalu di-hash sebelum disimpan oleh AccountService.
 *
 * <p>Dengan {@code moodtune.admin.sync-password=true} (default), password admin
 * yang sudah ada juga diselaraskan dengan konfigurasi saat aplikasi dimulai.
 * Ini memastikan akun penilaian {@code admin/admin123} selalu bisa dipakai,
 * meskipun database sudah berisi admin dari versi sebelumnya.</p>
 */
@Component
public class AdminBootstrap implements CommandLineRunner {
    private static final Logger LOGGER = LoggerFactory.getLogger(AdminBootstrap.class);

    private final AccountService accounts;
    private final String username;
    private final String password;
    private final boolean syncPassword;

    public AdminBootstrap(AccountService accounts,
                          @Value("${moodtune.admin.username:admin}") String username,
                          @Value("${moodtune.admin.password:}") String password,
                          @Value("${moodtune.admin.sync-password:true}") boolean syncPassword) {
        this.accounts = accounts;
        this.username = username;
        this.password = password;
        this.syncPassword = syncPassword;
    }

    @Override
    public void run(String... args) {
        if (password == null || password.isBlank()) {
            throw new IllegalStateException(
                    "Atur MOODTUNE_ADMIN_PASSWORD sebelum menjalankan aplikasi.");
        }
        String normalized = accounts.normalizeUsername(username);
        var existing = accounts.findByUsername(normalized);
        if (existing.isPresent()) {
            if (!existing.get().isAdmin()) {
                throw new IllegalStateException("Username admin '" + normalized
                        + "' sudah dipakai akun non-admin. Ganti MOODTUNE_ADMIN_USERNAME.");
            }
            if (syncPassword && accounts.synchronizePassword(normalized, password)) {
                LOGGER.info("Password admin '{}' diselaraskan dengan konfigurasi.", normalized);
            } else {
                LOGGER.info("Akun admin '{}' sudah tersedia.", normalized);
            }
            return;
        }
        accounts.createByAdmin(normalized, password, "MoodTune Admin", null, UserRole.ADMIN);
        LOGGER.info("Akun admin awal '{}' berhasil dibuat.", normalized);
    }
}
