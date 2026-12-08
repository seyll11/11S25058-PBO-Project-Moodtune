package id.nadarasa.adapter.persistence;

import id.nadarasa.adapter.persistence.entity.PlayEventEntity;
import id.nadarasa.adapter.persistence.repository.PlayEventRepository;
import id.nadarasa.domain.port.PlayHistoryPort;
import id.nadarasa.model.PlayEvent;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;

@Repository
public class JpaPlayHistoryAdapter implements PlayHistoryPort {
    private final PlayEventRepository events;

    public JpaPlayHistoryAdapter(PlayEventRepository events) {
        this.events = events;
    }

    @Override
    public PlayEvent save(PlayEvent event) {
        PlayEventEntity entity = events.save(PlayEventEntity.create(event.getUsername(), event.getTitle(),
                event.getArtist(), event.getKind(), event.getPlayedAt()));
        return toDomain(entity);
    }

    @Override
    public List<PlayEvent> findRecentByUsername(String username, int limit) {
        int size = Math.max(1, Math.min(limit, 50));
        return events.findAllByUsernameOrderByPlayedAtDescIdDesc(username, PageRequest.of(0, size))
                .stream().map(this::toDomain).toList();
    }

    @Override
    public List<PlayEvent> findRecent(int limit) {
        int size = Math.max(1, Math.min(limit, 100));
        return events.findAllByOrderByPlayedAtDescIdDesc(PageRequest.of(0, size))
                .stream().map(this::toDomain).toList();
    }

    @Override
    public List<PlayEvent> findPlayedSince(LocalDateTime start) {
        return events.findAllByPlayedAtGreaterThanEqualOrderByPlayedAtAsc(start)
                .stream().map(this::toDomain).toList();
    }

    @Override
    public long count() {
        return events.count();
    }

    @Override
    public long countByUsername(String username) {
        return events.countByUsername(username);
    }

    @Override
    @Transactional
    public void deleteByUsername(String username) {
        events.deleteByUsername(username);
    }

    private PlayEvent toDomain(PlayEventEntity entity) {
        return new PlayEvent(entity.getId(), entity.getUsername(), entity.getTitle(), entity.getArtist(),
                entity.getKind(), entity.getPlayedAt());
    }
}
