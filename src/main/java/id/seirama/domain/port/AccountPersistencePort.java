package id.seirama.domain.port;

import id.seirama.model.UserAccount;
import id.seirama.model.UserRole;

import java.util.List;
import java.util.Optional;

/**
 * Port penyimpanan akun. Implementasi JPA berada di lapisan adapter.
 */
public interface AccountPersistencePort {
    Optional<UserAccount> findById(long id);
    Optional<UserAccount> findByUsername(String username);
    boolean existsByUsername(String username);
    List<UserAccount> findAllOrdered();
    List<UserAccount> findRecent(int limit);
    UserAccount save(UserAccount account);
    void delete(UserAccount account);
    long count();
    long countActive();
    long countActiveAdmins();
    Optional<UserAccount> findFirstByRole(UserRole role);
}
