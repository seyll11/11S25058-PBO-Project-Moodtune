package id.nadarasa.adapter.persistence.repository;

import id.nadarasa.adapter.persistence.entity.SongEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface SongRepository extends JpaRepository<SongEntity, Long> {
    List<SongEntity> findAllByOrderByCreatedAtDescIdDesc();
    java.util.Optional<SongEntity> findFirstByTitleIgnoreCaseAndArtistIgnoreCase(String title, String artist);
}
