package id.nadarasa.domain.port;

import id.nadarasa.model.PlayEvent;

import java.time.LocalDateTime;
import java.util.List;

/**
 * Port riwayat pemutaran. Menyimpan aktivitas nyata pengguna untuk
 * Recently Played dan dashboard admin.
 */
public interface PlayHistoryPort {
    PlayEvent save(PlayEvent event);
    List<PlayEvent> findRecentByUsername(String username, int limit);
    List<PlayEvent> findRecent(int limit);
    List<PlayEvent> findPlayedSince(LocalDateTime start);
    long count();
    long countByUsername(String username);
    void deleteByUsername(String username);
}
