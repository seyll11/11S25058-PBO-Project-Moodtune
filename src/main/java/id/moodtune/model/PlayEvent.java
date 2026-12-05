package id.moodtune.model;

import java.time.LocalDateTime;

/**
 * Riwayat pemutaran nyata yang dicatat ketika pengguna menekan tombol putar.
 * Data ini dipakai untuk bagian "Recently Played" dan grafik aktivitas admin.
 */
public class PlayEvent {
    private final Long id;
    private final String username;
    private final String title;
    private final String artist;
    private final String kind;
    private final LocalDateTime playedAt;

    public PlayEvent(String username, String title, String artist, String kind) {
        this(null, username, title, artist, kind, LocalDateTime.now());
    }

    public PlayEvent(Long id, String username, String title, String artist, String kind,
                     LocalDateTime playedAt) {
        this.id = id;
        this.username = username;
        this.title = title;
        this.artist = artist;
        this.kind = kind;
        this.playedAt = playedAt;
    }

    public Long getId() { return id; }
    public String getUsername() { return username; }
    public String getTitle() { return title; }
    public String getArtist() { return artist; }
    public String getKind() { return kind; }
    public LocalDateTime getPlayedAt() { return playedAt; }

    public boolean isVideo() {
        return "video".equals(kind);
    }
}
