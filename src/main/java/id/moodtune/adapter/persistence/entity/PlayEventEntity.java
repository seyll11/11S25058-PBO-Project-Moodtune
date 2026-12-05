package id.moodtune.adapter.persistence.entity;

import jakarta.persistence.*;

import java.time.LocalDateTime;

@Entity
@Table(name = "moodtune_play_events", indexes = {
        @Index(name = "idx_play_events_username", columnList = "username"),
        @Index(name = "idx_play_events_played_at", columnList = "played_at")
})
public class PlayEventEntity {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, length = 40)
    private String username;

    @Column(nullable = false, length = 160)
    private String title;

    @Column(length = 160)
    private String artist;

    @Column(nullable = false, length = 20)
    private String kind;

    @Column(name = "played_at", nullable = false)
    private LocalDateTime playedAt = LocalDateTime.now();

    protected PlayEventEntity() {
    }

    public static PlayEventEntity create(String username, String title, String artist, String kind,
                                         LocalDateTime playedAt) {
        PlayEventEntity entity = new PlayEventEntity();
        entity.username = username;
        entity.title = title;
        entity.artist = artist;
        entity.kind = kind;
        entity.playedAt = playedAt;
        return entity;
    }

    public Long getId() { return id; }
    public String getUsername() { return username; }
    public String getTitle() { return title; }
    public String getArtist() { return artist; }
    public String getKind() { return kind; }
    public LocalDateTime getPlayedAt() { return playedAt; }
}
