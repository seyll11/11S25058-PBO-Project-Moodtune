package id.nadarasa.usecase;

import id.nadarasa.model.Mood;
import id.nadarasa.model.Song;

import java.util.Comparator;
import java.util.List;
import java.util.Optional;

/**
 * Rekomendasi lokal berbasis mood. Tidak membutuhkan API eksternal sehingga
 * halaman utama tetap hidup meskipun GEMINI_API_KEY belum diatur.
 */
public class MoodRecommendationService {

    public List<Song> recommend(Mood mood, List<Song> songs, int limit) {
        if (songs == null || songs.isEmpty()) {
            return List.of();
        }
        int max = Math.max(1, limit);
        if (mood == null) {
            return songs.stream().limit(max).toList();
        }
        return songs.stream()
                .map(song -> new ScoredSong(song, score(mood, song)))
                .sorted(Comparator.comparingInt(ScoredSong::score).reversed()
                        .thenComparing(scored -> scored.song().getCreatedAt(),
                                Comparator.nullsLast(Comparator.reverseOrder())))
                .limit(max)
                .map(ScoredSong::song)
                .toList();
    }

    public Optional<Mood> resolveMood(String text) {
        if (text == null || text.isBlank()) {
            return Optional.empty();
        }
        Optional<Mood> bySlug = Mood.fromSlug(text);
        if (bySlug.isPresent()) {
            return bySlug;
        }
        String lower = text.toLowerCase();
        for (Mood mood : Mood.values()) {
            if (lower.contains(mood.getLabel().toLowerCase()) || mood.matches(lower)) {
                return Optional.of(mood);
            }
        }
        return Optional.empty();
    }

    public long countMatching(Mood mood, List<Song> songs) {
        if (mood == null || songs == null) {
            return 0;
        }
        return songs.stream().filter(song -> score(mood, song) > 0).count();
    }

    private int score(Mood mood, Song song) {
        int score = 0;
        String genre = song.getGenre() == null ? "" : song.getGenre();
        String note = song.getMoodNote() == null ? "" : song.getMoodNote();
        for (String keyword : mood.getKeywords()) {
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
