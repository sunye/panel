package capstone.core.service;

import capstone.core.entity.user.UserRole;

import java.util.List;

public interface UserRoleService {

    /**
     * Retrieve all roles in the repository
     * @return null if none
     */
    List<UserRole> findAll();

    UserRole findByRole(String role);

    void saveRole(UserRole role);
}
