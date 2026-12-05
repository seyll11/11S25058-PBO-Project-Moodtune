package id.moodtune.adapter.persistence;

import id.moodtune.adapter.persistence.entity.UserEntity;
import id.moodtune.adapter.persistence.repository.UserRepository;
import id.moodtune.domain.port.AccountPersistencePort;
import id.moodtune.model.UserAccount;
import id.moodtune.model.UserRole;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public class JpaAccountPersistenceAdapter implements AccountPersistencePort {
    private final UserRepository users;

    public JpaAccountPersistenceAdapter(UserRepository users) {
        this.users = users;
    }

    @Override
    public Optional<UserAccount> findById(long id) {
        return users.findById(id).map(this::toDomain);
    }

    @Override
    public Optional<UserAccount> findByUsername(String username) {
        return users.findByUsernameIgnoreCase(username).map(this::toDomain);
    }

    @Override
    public boolean existsByUsername(String username) {
        return users.existsByUsernameIgnoreCase(username);
    }

    @Override
    public List<UserAccount> findAllOrdered() {
        return users.findAllByOrderByCreatedAtDescIdDesc().stream().map(this::toDomain).toList();
    }

    @Override
    public List<UserAccount> findRecent(int limit) {
        int size = Math.max(1, Math.min(limit, 50));
        return users.findAllByOrderByLastLoginAtDescIdDesc(PageRequest.of(0, size))
                .stream().map(this::toDomain).toList();
    }

    @Override
    public UserAccount save(UserAccount account) {
        UserEntity entity = account.getId() == null
                ? UserEntity.create(account.getUsername())
                : users.findById(account.getId())
                    .orElseGet(() -> UserEntity.create(account.getUsername()));
        entity.update(account.getPasswordHash(), account.getDisplayName(), account.getEmail(),
                account.getRole(), account.isActive(), account.getAvatarVariant());
        if (account.getLastLoginAt() != null) {
            entity.recordLogin(account.getLastLoginAt());
        }
        return toDomain(users.save(entity));
    }

    @Override
    public void delete(UserAccount account) {
        users.deleteById(account.getId());
    }

    @Override
    public long count() {
        return users.count();
    }

    @Override
    public long countActive() {
        return users.countByActiveTrue();
    }

    @Override
    public long countActiveAdmins() {
        return users.countByRoleAndActiveTrue(UserRole.ADMIN);
    }

    @Override
    public Optional<UserAccount> findFirstByRole(UserRole role) {
        return users.findFirstByRoleAndActiveTrue(role).map(this::toDomain);
    }

    private UserAccount toDomain(UserEntity entity) {
        return new UserAccount(entity.getId(), entity.getUsername(), entity.getPasswordHash(),
                entity.getDisplayName(), entity.getEmail(), entity.getRole(), entity.isActive(),
                entity.getAvatarVariant(), entity.getCreatedAt(), entity.getLastLoginAt());
    }
}
