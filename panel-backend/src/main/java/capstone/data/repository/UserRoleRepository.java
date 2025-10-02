package capstone.data.repository;

import capstone.core.entity.user.UserRole;
import org.springframework.data.jpa.repository.JpaRepository;

public interface UserRoleRepository extends JpaRepository<UserRole, Long>{

    /**
     * Find a user role by his role
     * @param role role to be find in repository
     * @return the user role find, null if none
     */
    UserRole findByRole(String role);
}
