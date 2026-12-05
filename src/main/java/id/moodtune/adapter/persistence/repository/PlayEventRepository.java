package id.moodtune.adapter.persistence.repository;

import id.moodtune.adapter.persistence.entity.PlayEventEntity;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

import java.time.LocalDateTime;
import java.util.List;

public interface PlayEventRepository extends JpaRepository<PlayEventEntity, Long> {
    List<PlayEventEntity> findAllByUsernameOrderByPlayedAtDescIdDesc(String username, Pageable pageable);

    List<PlayEventEntity> findAllByOrderByPlayedAtDescIdDesc(Pageable pageable);

    List<PlayEventEntity> findAllByPlayedAtGreaterThanEqualOrderByPlayedAtAsc(LocalDateTime start);

    long countByUsername(String username);

    void deleteByUsername(String username);
}
