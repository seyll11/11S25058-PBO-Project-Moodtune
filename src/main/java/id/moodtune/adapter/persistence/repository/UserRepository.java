package id.moodtune.adapter.persistence.repository;

import id.moodtune.adapter.persistence.entity.UserEntity;
import id.moodtune.model.UserRole;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface UserRepository extends JpaRepository<UserEntity, Long> {
    Optional<UserEntity> findByUsernameIgnoreCase(String username);

    boolean existsByUsernameIgnoreCase(String username);

    List<UserEntity> findAllByOrderByCreatedAtDescIdDesc();

    List<UserEntity> findAllByOrderByLastLoginAtDescIdDesc(Pageable pageable);

    long countByActiveTrue();

    long countByRoleAndActiveTrue(UserRole role);

    Optional<UserEntity> findFirstByRoleAndActiveTrue(UserRole role);
}
