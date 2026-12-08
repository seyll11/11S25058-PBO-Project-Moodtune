package id.seirama.usecase;

import id.seirama.model.Activity;
import id.seirama.model.Song;

import java.util.Comparator;
import java.util.List;
import java.util.Optional;

/**
 * Rekomendasi lokal berbasis activity. Tidak membutuhkan API eksternal sehingga
 * halaman utama tetap hidup meskipun GEMINI_API_KEY belum diatur.
 */
public class ActivityRecommendationService {

    public List<Song> recommend(Activity activity, List<Song> songs, int limit) {
        if (songs == null || songs.isEmpty()) {
            return List.of();
        }
        int max = Math.max(1, limit);
        if (activity == null) {
            return songs.stream().limit(max).toList();
        }
        return songs.stream()
                .map(song -> new ScoredSong(song, score(activity, song)))
                .sorted(Comparator.comparingInt(ScoredSong::score).reversed()
                        .thenComparing(scored -> scored.song().getCreatedAt(),
                                Comparator.nullsLast(Comparator.reverseOrder())))
                .limit(max)
                .map(ScoredSong::song)
                .toList();
    }

    public Optional<Activity> resolveActivity(String text) {
        if (text == null || text.isBlank()) {
            return Optional.empty();
        }
        Optional<Activity> bySlug = Activity.fromSlug(text);
        if (bySlug.isPresent()) {
            return bySlug;
        }
        String lower = text.toLowerCase();
        for (Activity activity : Activity.values()) {
            if (lower.contains(activity.getLabel().toLowerCase()) || activity.matches(lower)) {
                return Optional.of(activity);
            }
        }
        return Optional.empty();
    }

    public long countMatching(Activity activity, List<Song> songs) {
        if (activity == null || songs == null) {
            return 0;
        }
        return songs.stream().filter(song -> score(activity, song) > 0).count();
    }

    private int score(Activity activity, Song song) {
        int score = 0;
        String genre = song.getGenre() == null ? "" : song.getGenre();
        String note = song.getActivityNote() == null ? "" : song.getActivityNote();
        for (String keyword : activity.getKeywords()) {
            if (genre.toLowerCase().contains(keyword)) {
                score += 4;
            }
            if (note.toLowerCase().contains(keyword)) {
                score += 3;
            }
            if (song.getTitle() != null && song.getTitle().toLowerCase().contains(keyword)) {
                score += 1;
            }
        }
        return score;
    }

    private record ScoredSong(Song song, int score) {
    }
}
