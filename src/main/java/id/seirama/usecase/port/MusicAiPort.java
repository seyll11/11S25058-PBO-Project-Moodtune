package id.seirama.usecase.port;

import id.seirama.model.Song;
import id.seirama.usecase.dto.GeneratedPlaylistDraft;
import id.seirama.usecase.dto.SoundscapeBlueprint;
import java.util.List;

public interface MusicAiPort {
    String answer(String mode, String prompt, List<Song> songs);
    GeneratedPlaylistDraft generatePlaylistDraft(String prompt, int requestedCount, List<Song> songs);
    SoundscapeBlueprint composeSoundscape(String prompt);
}
