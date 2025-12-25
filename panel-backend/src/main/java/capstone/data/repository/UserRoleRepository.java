package capstone.data.repository;

import capstone.core.entity.user.UserRole;
import io.quarkus.hibernate.orm.panache.PanacheRepository;
import jakarta.enterprise.context.ApplicationScoped;

@ApplicationScoped
public class UserRoleRepository implements PanacheRepository<UserRole> {

    /**
     * Find a user role by his role
     * @param role role to be find in repository
     * @return the user role find, null if none
     */
    public UserRole findByRole(String role) {
        return find("role", role).firstResult();
    }
}
