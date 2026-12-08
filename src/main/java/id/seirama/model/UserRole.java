package id.seirama.model;

/**
 * Peran pengguna pada aplikasi Seirama.
 */
public enum UserRole {
    ADMIN("Admin", "Akses penuh ke seluruh koleksi dan dashboard admin"),
    USER("Listener", "Akses ke koleksi, playlist, jejak aktivitas, dan Studio AI");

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
