package id.moodtune.usecase.dto;

import java.time.LocalDate;

/**
 * Titik data aktivitas harian untuk grafik dashboard admin.
 */
public record DailyCount(LocalDate date, String label, long count, int percent) {
}
