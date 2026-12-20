package TaskManagement.Repository;

import TaskManagement.Entity.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface UserRepository extends JpaRepository<User, Long> {
    Optional<User> findByname(String name);
    Optional<User> findByEmail(String email);
    Optional<User> findByAuthUserUsername(String username);
    boolean existsByAuthUserUsername(String username);
}
