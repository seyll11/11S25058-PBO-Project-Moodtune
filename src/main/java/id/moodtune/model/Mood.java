package id.moodtune.model;

import java.util.Arrays;
import java.util.List;
import java.util.Optional;

/**
 * Enumerasi mood utama MoodTune. Setiap mood membawa kata kunci rekomendasi,
 * warna visual, dan preset prompt AI. Dengan begitu logika mood tidak tersebar
 * di controller atau template.
 */
public enum Mood {
    HAPPY("happy", "Happy", "Cerah dan penuh energi", "sun",
            "linear-gradient(135deg,#ffb84d,#ff6b9d)",
            List.of("pop", "dance", "funk", "disco", "party", "bahagia", "cerah", "upbeat"),
            "Aku sedang merasa bahagia. Rekomendasikan lagu ceria dan upbeat yang bisa merayakan momen ini."),
    SAD("sad", "Sad", "Ruang untuk merasa dan pulih", "cloud",
            "linear-gradient(135deg,#5b8cff,#8b5cf6)",
            List.of("blues", "sad", "melancholy", "ambient", "galau", "sedih", "piano", "slow"),
            "Aku sedang merasa galau. Rekomendasikan lagu yang bisa menemani dan membantu menenangkan suasana hati."),
    RELAX("relax", "Relax", "Pelankan tempo, nikmati momen", "moon",
            "linear-gradient(135deg,#2dd4bf,#38bdf8)",
            List.of("acoustic", "jazz", "lo-fi", "lofi", "chill", "santai", "ambient", "folk"),
            "Aku ingin bersantai. Rekomendasikan lagu yang lembut dan menenangkan untuk menemani waktu istirahat."),
    FOCUS("focus", "Focus", "Temani belajar dan bekerja", "target",
            "linear-gradient(135deg,#60a5fa,#6366f1)",
            List.of("instrumental", "classical", "electronic", "ambient", "fokus", "study", "piano"),
            "Aku ingin fokus belajar atau bekerja. Rekomendasikan musik yang tidak mengganggu konsentrasi."),
    ENERGETIC("energetic", "Energetic", "Energi baru untuk harimu", "bolt",
            "linear-gradient(135deg,#f97316,#ef4444)",
            List.of("rock", "edm", "electronic", "hip-hop", "metal", "semangat", "workout", "power"),
            "Aku ingin merasa lebih semangat. Rekomendasikan lagu yang energik untuk menemani aktivitasku."),
    ROMANTIC("romantic", "Romantic", "Untuk hati yang sedang jatuh cinta", "heart",
            "linear-gradient(135deg,#ec4899,#a855f7)",
            List.of("r&b", "soul", "ballad", "romantis", "love", "romance", "acoustic", "slow"),
            "Aku sedang ingin merasakan suasana romantis. Rekomendasikan lagu cinta yang hangat dan intim.");

    private final String slug;
    private final String label;
    private final String tagline;
    private final String icon;
    private final String gradient;
    private final List<String> keywords;
    private final String prompt;

    Mood(String slug, String label, String tagline, String icon, String gradient,
         List<String> keywords, String prompt) {
        this.slug = slug;
        this.label = label;
        this.tagline = tagline;
        this.icon = icon;
        this.gradient = gradient;
        this.keywords = keywords;
        this.prompt = prompt;
    }

    public static Optional<Mood> fromSlug(String value) {
        if (value == null || value.isBlank()) {
            return Optional.empty();
        }
        String normalized = value.trim().toLowerCase();
        return Arrays.stream(values()).filter(mood -> mood.slug.equals(normalized)).findFirst();
    }

    public boolean matches(String text) {
        if (text == null || text.isBlank()) {
            return false;
        }
        String lower = text.toLowerCase();
        return keywords.stream().anyMatch(lower::contains);
    }

    public String getSlug() { return slug; }
    public String getLabel() { return label; }
    public String getTagline() { return tagline; }
    public String getIcon() { return icon; }
    public String getGradient() { return gradient; }
    public List<String> getKeywords() { return keywords; }
    public String getPrompt() { return prompt; }
}
