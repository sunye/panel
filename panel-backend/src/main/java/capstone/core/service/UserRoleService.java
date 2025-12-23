package capstone.core.service;

import capstone.core.entity.user.UserRole;
import capstone.core.service.exception.RoleNotFoundException;

import java.util.List;

public interface UserRoleService {

    /**
     * Retrieve all roles in the repository
     * @return all roles in the repository
     */
    List<UserRole> findAll();

    /**
     * Retrieve a role
     * @param role, the name of the role
     * @return the role corresponding to the role name
     * @throws RoleNotFoundException if the role name does not correspond to any role
     */
    UserRole findByRole(String role);


    /**
     * Create a role (if it does not already exist)
     * @param role, the role name
     */
    void saveRole(UserRole role);
}
