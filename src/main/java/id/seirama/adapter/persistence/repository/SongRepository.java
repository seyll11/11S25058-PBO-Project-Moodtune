package id.seirama.adapter.persistence.repository;

import id.seirama.adapter.persistence.entity.SongEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface SongRepository extends JpaRepository<SongEntity, Long> {
    List<SongEntity> findAllByOrderByCreatedAtDescIdDesc();
    java.util.Optional<SongEntity> findFirstByTitleIgnoreCaseAndArtistIgnoreCase(String title, String artist);
}
