package id.seirama.domain.port;

import id.seirama.model.ActivityJournal;
import id.seirama.model.Playlist;
import id.seirama.model.PlaylistTrack;
import id.seirama.model.Song;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

public interface MusicPersistencePort {
    List<Song> findSongsOrdered();
    List<Song> findAllSongs();
    Optional<Song> findSongById(long id);
    Optional<Song> findSongByTitleAndArtist(String title, String artist);
    Song saveSong(Song song);
    void deleteSong(Song song);

    List<Playlist> findPlaylistsOrdered();
    List<Playlist> findAllPlaylists();
    Optional<Playlist> findPlaylistById(long id);
    Playlist savePlaylist(Playlist playlist);
    void deletePlaylist(Playlist playlist);

    List<PlaylistTrack> findTracksByPlaylist(Playlist playlist);
    boolean hasTrack(Playlist playlist, Song song);
    PlaylistTrack saveTrack(PlaylistTrack track);
    List<PlaylistTrack> saveTracks(List<PlaylistTrack> tracks);
    void deleteTrack(Playlist playlist, Song song);
    void deleteTracksBySong(Song song);

    List<ActivityJournal> findJournalsOrdered();
    List<ActivityJournal> findAllJournals();
    List<ActivityJournal> findJournalsByDateRange(LocalDate start, LocalDate end);
    Optional<ActivityJournal> findJournalById(long id);
    ActivityJournal saveJournal(ActivityJournal journal);
    List<ActivityJournal> saveJournals(List<ActivityJournal> journals);
    void deleteJournal(ActivityJournal journal);
}
