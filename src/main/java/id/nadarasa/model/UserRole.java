package id.nadarasa.model;

/**
 * Peran pengguna pada aplikasi Nadarasa.
 */
public enum UserRole {
    ADMIN("Admin", "Akses penuh ke seluruh koleksi dan dashboard admin"),
    USER("Listener", "Akses ke koleksi, playlist, jurnal mood, dan AI Studio");

    private final String label;
    private final String description;

    UserRole(String label, String description) {
        this.label = label;
        this.description = description;
    }

    public String getLabel() {
        return label;
    }

    public String getDescription() {
        return description;
    }
}
