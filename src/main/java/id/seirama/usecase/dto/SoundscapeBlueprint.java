package id.seirama.usecase.dto;

import java.util.List;

public record SoundscapeBlueprint(
        String title,
        String activityDescription,
        int bpm,
        String waveform,
        String scaleName,
        List<Chord> chords
) {
    public record Chord(String name, List<Double> frequencies, List<Double> melodyFrequencies) {
    }
}
