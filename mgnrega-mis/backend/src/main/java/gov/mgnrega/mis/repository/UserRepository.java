package gov.mgnrega.mis.repository;

import gov.mgnrega.mis.model.User;
import gov.mgnrega.mis.model.UserRole;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface UserRepository extends JpaRepository<User, Long> {
    Optional<User> findByUsername(String username);
    Optional<User> findByEmail(String email);
    List<User> findByRole(UserRole role);
    List<User> findByDistrict(String district);
    boolean existsByUsername(String username);
    boolean existsByEmail(String email);
}
