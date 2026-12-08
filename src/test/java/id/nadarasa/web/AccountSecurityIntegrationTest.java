package id.nadarasa.web;

import id.nadarasa.model.UserAccount;
import id.nadarasa.service.AccountService;
import id.nadarasa.usecase.MusicService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.mock.web.MockHttpSession;
import org.springframework.test.web.servlet.MockMvc;

import static org.hamcrest.Matchers.containsString;
import static org.hamcrest.Matchers.not;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.redirectedUrl;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest(properties = {
        "spring.datasource.url=jdbc:h2:mem:nadarasa-account-test;DB_CLOSE_DELAY=-1",
        "spring.jpa.hibernate.ddl-auto=create-drop",
        "nadarasa.gemini.api-key=",
        "nadarasa.admin.username=admin",
        "nadarasa.admin.password=admin-pass-2026"
})
@AutoConfigureMockMvc
class AccountSecurityIntegrationTest {
    @Autowired private MockMvc mvc;
    @Autowired private AccountService accounts;
    @Autowired private MusicService music;

    @Test
    void registersABcryptAccountLogsInAndRecordsRealPlayHistory() throws Exception {
        mvc.perform(post("/register").with(csrf())
                        .param("username", "nadia.listens")
                        .param("displayName", "Nadia Putri")
                        .param("email", "nadia@example.com")
                        .param("password", "nadarasa123")
                        .param("confirmPassword", "nadarasa123"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/login?registered"));

        UserAccount account = accounts.findByUsername("nadia.listens").orElseThrow();
        assertEquals("Nadia Putri", account.getDisplayName());
        assertTrue(account.getRole().name().equals("USER"));
        assertFalse(account.getPasswordHash().contains("nadarasa123"));
        assertTrue(account.getPasswordHash().startsWith("$2"));

        MockHttpSession session = login("nadia.listens", "nadarasa123");

        mvc.perform(get("/").session(session))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("Nadia")))
                .andExpect(content().string(containsString("Mini-player Nadarasa")));

        mvc.perform(get("/admin").session(session))
                .andExpect(status().isForbidden());

        mvc.perform(post("/api/plays").session(session).with(csrf())
                        .param("title", "Malam yang Tenang")
                        .param("artist", "Nadarasa Collective")
                        .param("kind", "audio"))
                .andExpect(status().isNoContent());

        mvc.perform(get("/profile").session(session))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("Malam yang Tenang")))
                .andExpect(content().string(containsString("1")));

        mvc.perform(get("/").session(session))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("Malam yang Tenang")));

        mvc.perform(post("/profile").session(session).with(csrf())
                        .param("displayName", "Nadia P.")
                        .param("email", "nadia.p@example.com"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/profile"));

        mvc.perform(get("/profile").session(session))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("Nadia P.")));

        mvc.perform(post("/profile/password").session(session).with(csrf())
                        .param("currentPassword", "nadarasa123")
                        .param("newPassword", "nadarasa456")
                        .param("confirmPassword", "nadarasa456"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/profile"));

        mvc.perform(post("/login").with(csrf())
                        .param("username", "nadia.listens")
                        .param("password", "nadarasa123"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/login?error"));

        login("nadia.listens", "nadarasa456");
    }

    @Test
    void adminCanOpenEveryManagementPageAndManageUsersWithHashedPasswords() throws Exception {
        MockHttpSession session = login("admin", "admin-pass-2026");

        mvc.perform(get("/admin").session(session))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("Dashboard administrator")))
                .andExpect(content().string(containsString("Total pemutaran")));

        mvc.perform(get("/admin/users").session(session))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("Manajemen akses")))
                .andExpect(content().string(containsString("admin")));

        mvc.perform(get("/admin/users/new").session(session))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("Tambah pengguna")));

        mvc.perform(post("/songs").session(session).with(csrf())
                        .param("title", "Admin Track")
                        .param("artist", "Admin Artist")
                        .param("genre", "Electronic")
                        .param("releaseYear", "2025")
                        .param("moodNote", "Kontrol ruang kendali"))
                .andExpect(status().is3xxRedirection());

        var song = music.songs().stream()
                .filter(item -> item.getTitle().equals("Admin Track"))
                .findFirst().orElseThrow();

        mvc.perform(post("/playlists").session(session).with(csrf())
                        .param("name", "Admin Mix")
                        .param("description", "Kurasi admin")
                        .param("moodTag", "Focus")
                        .param("coverVariant", "focus"))
                .andExpect(status().is3xxRedirection());

        mvc.perform(get("/admin/music").session(session))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("Manajemen musik")))
                .andExpect(content().string(containsString("Admin Track")))
                .andExpect(content().string(containsString("Admin Artist")));

        mvc.perform(get("/admin/playlists").session(session))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("Playlist admin")))
                .andExpect(content().string(containsString("Admin Mix")));

        mvc.perform(post("/admin/users").session(session).with(csrf())
                        .param("username", "managed.listener")
                        .param("displayName", "Managed Listener")
                        .param("email", "managed@example.com")
                        .param("password", "managed123")
                        .param("confirmPassword", "managed123")
                        .param("role", "USER"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/admin/users"));

        UserAccount managed = accounts.findByUsername("managed.listener").orElseThrow();
        assertNotEquals("managed123", managed.getPasswordHash());
        assertTrue(managed.getPasswordHash().startsWith("$2"));

        mvc.perform(get("/admin/users/{id}/edit", managed.getId()).session(session))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("Edit pengguna")))
                .andExpect(content().string(containsString("managed.listener")));

        mvc.perform(post("/admin/users/{id}", managed.getId()).session(session).with(csrf())
                        .param("displayName", "Managed Listener Updated")
                        .param("email", "updated@example.com")
                        .param("role", "USER")
                        .param("active", "true"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/admin/users"));
        assertEquals("Managed Listener Updated",
                accounts.require(managed.getId()).getDisplayName());

        mvc.perform(post("/admin/users/{id}/toggle", managed.getId()).session(session).with(csrf()))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/admin/users"));
        assertFalse(accounts.require(managed.getId()).isActive());

        mvc.perform(post("/admin/users/{id}/delete", managed.getId()).session(session).with(csrf()))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/admin/users"));
        assertTrue(accounts.findByUsername("managed.listener").isEmpty());

        mvc.perform(post("/api/plays").session(session).with(csrf())
                        .param("title", song.getTitle())
                        .param("artist", song.getArtist())
                        .param("kind", "video"))
                .andExpect(status().isNoContent());

        mvc.perform(get("/admin").session(session))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("Admin Track")))
                .andExpect(content().string(containsString("Admin Mix")));
    }

    @Test
    void rejectsMismatchedRegistrationAndAdminOnlyRoutesForGuests() throws Exception {
        mvc.perform(post("/register").with(csrf())
                        .param("username", "badpass.user")
                        .param("displayName", "Bad Password")
                        .param("password", "nadarasa123")
                        .param("confirmPassword", "different123"))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("Konfirmasi password tidak cocok.")));

        assertTrue(accounts.findByUsername("badpass.user").isEmpty());

        mvc.perform(get("/admin"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("http://localhost/login"));

        mvc.perform(get("/register"))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("Buat akun Nadarasa")))
                .andExpect(content().string(not(containsString("${"))));
    }

    private MockHttpSession login(String username, String password) throws Exception {
        var result = mvc.perform(post("/login").with(csrf())
                        .param("username", username)
                        .param("password", password))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/"))
                .andReturn();
        return (MockHttpSession) result.getRequest().getSession(false);
    }
}
