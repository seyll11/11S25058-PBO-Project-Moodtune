package id.nadarasa.web;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.web.servlet.MockMvc;

import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.redirectedUrl;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/**
 * Memastikan akun penilaian bawaan admin/admin123 benar-benar dibuat
 * dan bisa dipakai tanpa mengatur environment variable apa pun.
 */
@SpringBootTest(properties = {
        "spring.datasource.url=jdbc:h2:mem:nadarasa-default-admin-test;DB_CLOSE_DELAY=-1",
        "spring.jpa.hibernate.ddl-auto=create-drop",
        "nadarasa.gemini.api-key="
})
@AutoConfigureMockMvc
class DefaultAdminLoginTest {
    @Autowired private MockMvc mvc;

    @Test
    void defaultAdminCredentialsCanLogIn() throws Exception {
        mvc.perform(post("/login").with(csrf())
                        .param("username", "admin")
                        .param("password", "admin123"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/"));
    }
}
