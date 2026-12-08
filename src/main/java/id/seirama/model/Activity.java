package id.seirama.model;

import java.util.Arrays;
import java.util.List;
import java.util.Optional;

/**
 * Enumerasi aktivitas utama Seirama. Setiap aktivitas membawa kata kunci rekomendasi,
 * warna visual, dan preset prompt AI. Dengan begitu logika aktivitas tidak tersebar
 * di controller atau template.
 */
public enum Activity {
    STUDY("belajar", "Belajar", "Fokus panjang tanpa terdistraksi", "target",
            "linear-gradient(135deg,#2f7fa8,#0f9b8e)",
            List.of("instrumental", "classical", "lo-fi", "lofi", "ambient", "piano", "study", "belajar", "fokus"),
            "Aku sedang belajar dan butuh fokus. Rekomendasikan musik instrumental yang tidak mengganggu konsentrasi."),
    WORKOUT("olahraga", "Olahraga", "Tempo tinggi untuk menjaga ritme", "bolt",
            "linear-gradient(135deg,#f97316,#ef4444)",
            List.of("edm", "rock", "hip-hop", "electronic", "metal", "workout", "gym", "olahraga", "semangat", "power"),
            "Aku sedang olahraga. Rekomendasikan lagu bertempo cepat dan bertenaga yang menjaga ritme latihanku."),
    TRAVEL("perjalanan", "Perjalanan", "Teman sepanjang jalan", "pin",
            "linear-gradient(135deg,#e8a23a,#f2c9a0)",
            List.of("pop", "indie", "folk", "road", "travel", "perjalanan", "country", "rock", "singalong"),
            "Aku sedang dalam perjalanan jauh. Rekomendasikan lagu yang enak dinyanyikan bersama dan cocok untuk di jalan."),
    COOKING("memasak", "Memasak", "Irama hangat di dapur", "flame",
            "linear-gradient(135deg,#f0b44c,#ef6b4a)",
            List.of("jazz", "soul", "funk", "bossa", "acoustic", "memasak", "masak", "kitchen", "latin"),
            "Aku sedang memasak di dapur. Rekomendasikan lagu hangat dan santai seperti jazz, soul, atau bossa nova."),
    SLEEP("tidur", "Tidur", "Pelan, lembut, mengantar lelap", "moon",
            "linear-gradient(135deg,#1e3a5f,#4f6d9a)",
            List.of("ambient", "sleep", "tidur", "piano", "calm", "lullaby", "nature", "slow", "instrumental"),
            "Aku mau tidur. Rekomendasikan musik yang sangat pelan dan menenangkan untuk mengantarku lelap."),
    GATHERING("berkumpul", "Berkumpul", "Seru bersama teman dan keluarga", "users",
            "linear-gradient(135deg,#0f9b8e,#e8a23a)",
            List.of("pop", "dance", "disco", "party", "berkumpul", "nongkrong", "karaoke", "dangdut", "funk"),
            "Aku sedang berkumpul dengan teman dan keluarga. Rekomendasikan lagu yang seru dan bisa dinikmati semua orang.");

    private final String slug;
    private final String label;
    private final String tagline;
    private final String icon;
    private final String gradient;
    private final List<String> keywords;
    private final String prompt;

    Activity(String slug, String label, String tagline, String icon, String gradient,
             List<String> keywords, String prompt) {
        this.slug = slug;
        this.label = label;
        this.tagline = tagline;
        this.icon = icon;
        this.gradient = gradient;
        this.keywords = keywords;
        this.prompt = prompt;
    }

    public static Optional<Activity> fromSlug(String value) {
        if (value == null || value.isBlank()) {
            return Optional.empty();
        }
        String normalized = value.trim().toLowerCase();
        return Arrays.stream(values()).filter(activity -> activity.slug.equals(normalized)).findFirst();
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
