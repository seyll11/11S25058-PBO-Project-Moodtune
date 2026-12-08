package id.nadarasa.web;

import id.nadarasa.model.UserAccount;
import id.nadarasa.model.UserRole;
import id.nadarasa.service.AccountService;
import id.nadarasa.usecase.MusicService;
import id.nadarasa.usecase.PlayHistoryService;
import id.nadarasa.web.form.UserCreateForm;
import id.nadarasa.web.form.UserEditForm;
import jakarta.validation.Valid;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.util.List;

@Controller
@RequestMapping("/admin")
public class AdminController {
    private final AccountService accounts;
    private final MusicService music;
    private final PlayHistoryService history;

    public AdminController(AccountService accounts, MusicService music, PlayHistoryService history) {
        this.accounts = accounts;
        this.music = music;
        this.history = history;
    }

    @GetMapping
    public String dashboard(Model model) {
        var songs = music.songs();
        var playlists = music.playlists();
        var insights = music.insights();
        List<UserAccount> users = accounts.all();
        model.addAttribute("activeTab", "admin");
        model.addAttribute("adminSection", "dashboard");
        model.addAttribute("totalUsers", users.size());
        model.addAttribute("activeUsers", accounts.countActive());
        model.addAttribute("adminUsers", accounts.countActiveAdmins());
        model.addAttribute("newUsersThisMonth", users.stream()
                .filter(user -> user.getCreatedAt() != null
                        && user.getCreatedAt().getMonth() == java.time.LocalDate.now().getMonth()
                        && user.getCreatedAt().getYear() == java.time.LocalDate.now().getYear())
                .count());
        model.addAttribute("insights", insights);
        model.addAttribute("songs", songs);
        model.addAttribute("playlists", playlists);
        model.addAttribute("totalPlays", history.count());
        model.addAttribute("recentPlays", history.recentAll(8));
        model.addAttribute("recentUsers", accounts.recent(5));
        model.addAttribute("activity", history.lastSevenDays());
        model.addAttribute("popularPlaylists", playlists.stream()
                .sorted((left, right) -> Integer.compare(right.getTracks().size(), left.getTracks().size()))
                .limit(5).toList());
        return "admin/dashboard";
    }

    @GetMapping("/users")
    public String users(@RequestParam(required = false) String q, Model model) {
        List<UserAccount> users = accounts.all();
        if (q != null && !q.isBlank()) {
            String needle = q.trim().toLowerCase();
            users = users.stream()
                    .filter(user -> contains(user.getUsername(), needle)
                            || contains(user.getDisplayName(), needle)
                            || contains(user.getEmail(), needle))
                    .toList();
        }
        model.addAttribute("activeTab", "admin");
        model.addAttribute("adminSection", "users");
        model.addAttribute("users", users);
        model.addAttribute("q", q == null ? "" : q);
        model.addAttribute("totalUsers", accounts.count());
        model.addAttribute("activeUsers", accounts.countActive());
        model.addAttribute("totalAdmins", accounts.countActiveAdmins());
        return "admin/users";
    }

    @GetMapping("/users/new")
    public String newUser(Model model) {
        model.addAttribute("activeTab", "admin");
        model.addAttribute("adminSection", "users");
        model.addAttribute("form", new UserCreateForm());
        model.addAttribute("roles", UserRole.values());
        return "admin/user-form";
    }

    @PostMapping("/users")
    public String createUser(@Valid @ModelAttribute("form") UserCreateForm form, BindingResult result,
                             Model model, RedirectAttributes redirect) {
        if (form.getPassword() != null && !form.getPassword().equals(form.getConfirmPassword())) {
            result.rejectValue("confirmPassword", "password.mismatch", "Konfirmasi password tidak cocok.");
        }
        if (!result.hasFieldErrors("username") && accounts.usernameExists(form.getUsername())) {
            result.rejectValue("username", "username.exists", "Username sudah digunakan.");
        }
        if (result.hasErrors()) {
            model.addAttribute("activeTab", "admin");
            model.addAttribute("adminSection", "users");
            model.addAttribute("roles", UserRole.values());
            return "admin/user-form";
        }
        try {
            accounts.createByAdmin(form.getUsername(), form.getPassword(), form.getDisplayName(),
                    form.getEmail(), form.getRole());
            redirect.addFlashAttribute("notice", "Pengguna baru berhasil dibuat.");
            return "redirect:/admin/users";
        } catch (IllegalArgumentException exception) {
            result.reject("user.failed", exception.getMessage());
            model.addAttribute("activeTab", "admin");
            model.addAttribute("adminSection", "users");
            model.addAttribute("roles", UserRole.values());
            return "admin/user-form";
        }
    }

    @GetMapping("/users/{id}/edit")
    public String editUser(@PathVariable long id, Model model) {
        UserAccount account = accounts.require(id);
        model.addAttribute("activeTab", "admin");
        model.addAttribute("adminSection", "users");
        model.addAttribute("form", new UserEditForm(account));
        model.addAttribute("user", account);
        model.addAttribute("roles", UserRole.values());
        return "admin/user-form";
    }

    @PostMapping("/users/{id}")
    public String updateUser(@PathVariable long id, @Valid @ModelAttribute("form") UserEditForm form,
                             BindingResult result, Model model, RedirectAttributes redirect) {
        if (form.getNewPassword() != null && !form.getNewPassword().isBlank()
                && !form.getNewPassword().equals(form.getConfirmPassword())) {
            result.rejectValue("confirmPassword", "password.mismatch", "Konfirmasi password tidak cocok.");
        }
        if (result.hasErrors()) {
            model.addAttribute("activeTab", "admin");
            model.addAttribute("adminSection", "users");
            model.addAttribute("user", accounts.require(id));
            model.addAttribute("roles", UserRole.values());
            return "admin/user-form";
        }
        try {
            accounts.adminUpdate(id, form.getDisplayName(), form.getEmail(), form.getRole(), form.isActive(),
                    form.getNewPassword(), form.getConfirmPassword());
            redirect.addFlashAttribute("notice", "Data pengguna berhasil diperbarui.");
            return "redirect:/admin/users";
        } catch (IllegalArgumentException exception) {
            result.reject("user.failed", exception.getMessage());
            model.addAttribute("activeTab", "admin");
            model.addAttribute("adminSection", "users");
            model.addAttribute("user", accounts.require(id));
            model.addAttribute("roles", UserRole.values());
            return "admin/user-form";
        }
    }

    @PostMapping("/users/{id}/toggle")
    public String toggleUser(@PathVariable long id, RedirectAttributes redirect) {
        try {
            accounts.toggleActive(id);
            redirect.addFlashAttribute("notice", "Status pengguna diperbarui.");
        } catch (IllegalArgumentException exception) {
            redirect.addFlashAttribute("error", exception.getMessage());
        }
        return "redirect:/admin/users";
    }

    @PostMapping("/users/{id}/delete")
    public String deleteUser(@PathVariable long id, Authentication authentication, RedirectAttributes redirect) {
        try {
            UserAccount removed = accounts.delete(id, authentication.getName());
            history.deleteForUser(removed.getUsername());
            redirect.addFlashAttribute("notice", "Pengguna berhasil dihapus.");
        } catch (IllegalArgumentException exception) {
            redirect.addFlashAttribute("error", exception.getMessage());
        }
        return "redirect:/admin/users";
    }

    @GetMapping("/music")
    public String music(@RequestParam(required = false) String q, Model model) {
        var songs = music.songs();
        if (q != null && !q.isBlank()) {
            String needle = q.trim().toLowerCase();
            songs = songs.stream()
                    .filter(song -> contains(song.getTitle(), needle)
                            || contains(song.getArtist(), needle)
                            || contains(song.getGenre(), needle))
                    .toList();
        }
        model.addAttribute("activeTab", "admin");
        model.addAttribute("adminSection", "music");
        model.addAttribute("songs", songs);
        model.addAttribute("q", q == null ? "" : q);
        return "admin/music";
    }

    @GetMapping("/playlists")
    public String playlists(@RequestParam(required = false) String q, Model model) {
        var playlists = music.playlists();
        if (q != null && !q.isBlank()) {
            String needle = q.trim().toLowerCase();
            playlists = playlists.stream()
                    .filter(playlist -> contains(playlist.getName(), needle)
                            || contains(playlist.getMoodTag(), needle))
                    .toList();
        }
        model.addAttribute("activeTab", "admin");
        model.addAttribute("adminSection", "playlists");
        model.addAttribute("playlists", playlists);
        model.addAttribute("q", q == null ? "" : q);
        return "admin/playlists";
    }

    private boolean contains(String value, String needle) {
        return value != null && value.toLowerCase().contains(needle);
    }
}
