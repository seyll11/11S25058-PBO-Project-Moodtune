package id.seirama.model;

import java.time.LocalDateTime;

public class Song {
    private final Long id;
    private String title;
    private String artist;
    private String genre;
    private Integer releaseYear;
    private String activityNote;
    private final LocalDateTime createdAt;

    public Song(String title, String artist, String genre, Integer releaseYear, String activityNote) {
        this(null, title, artist, genre, releaseYear, activityNote, LocalDateTime.now());
    }

    public Song(Long id, String title, String artist, String genre, Integer releaseYear,
                String activityNote, LocalDateTime createdAt) {
        this.id = id;
        this.title = title;
        this.artist = artist;
        this.genre = genre;
        this.releaseYear = releaseYear;
        this.activityNote = activityNote;
        this.createdAt = createdAt;
    }

    public Long getId() { return id; }
    public String getTitle() { return title; }
    public String getArtist() { return artist; }
    public String getGenre() { return genre; }
    public Integer getReleaseYear() { return releaseYear; }
    public String getActivityNote() { return activityNote; }
    public LocalDateTime getCreatedAt() { return createdAt; }

    public void update(String title, String artist, String genre, Integer releaseYear, String activityNote) {
        this.title = title;
        this.artist = artist;
        this.genre = genre;
        this.releaseYear = releaseYear;
        this.activityNote = activityNote;
    }
}
