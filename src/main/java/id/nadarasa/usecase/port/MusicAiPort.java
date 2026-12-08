package id.nadarasa.usecase.port;

import id.nadarasa.model.Song;
import id.nadarasa.usecase.dto.GeneratedPlaylistDraft;
import id.nadarasa.usecase.dto.SoundscapeBlueprint;
import java.util.List;

public interface MusicAiPort {
    String answer(String mode, String prompt, List<Song> songs);
    GeneratedPlaylistDraft generatePlaylistDraft(String prompt, int requestedCount, List<Song> songs);
    SoundscapeBlueprint composeSoundscape(String prompt);
}
