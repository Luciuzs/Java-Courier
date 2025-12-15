package lt.vgtu.fooddelivery.repository;

import lt.vgtu.fooddelivery.model.User;
import lt.vgtu.fooddelivery.model.UserRole;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface UserRepository extends JpaRepository<User, Integer> {

    // Basic queries - 100% veiks
    Optional<User> findByUsername(String username);
    Optional<User> findByEmail(String email);
    List<User> findByRole(UserRole role);
    List<User> findByIsActive(boolean isActive);

    // Existence checks
    boolean existsByUsername(String username);
    boolean existsByEmail(String email);
}