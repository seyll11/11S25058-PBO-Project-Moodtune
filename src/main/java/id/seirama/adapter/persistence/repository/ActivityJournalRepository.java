package id.seirama.adapter.persistence.repository;

import id.seirama.adapter.persistence.entity.ActivityJournalEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.EntityGraph;
import java.util.List;

public interface ActivityJournalRepository extends JpaRepository<ActivityJournalEntity, Long> {
    @EntityGraph(attributePaths = "linkedSong")
    List<ActivityJournalEntity> findAllByOrderByEntryDateDescIdDesc();

    @EntityGraph(attributePaths = "linkedSong")
    List<ActivityJournalEntity> findAllByEntryDateGreaterThanEqualAndEntryDateLessThan(
            java.time.LocalDate start, java.time.LocalDate end);
}
