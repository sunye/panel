package capstone.data.service;

import capstone.core.user.UserRole;

import java.util.List;

public interface UserRoleService {

    /**
     * Retrieve all roles in the repository
     * @return null if none
     */
    List<UserRole> findAll();

    UserRole findByRole(String role);

    UserRole saveRole(UserRole role);
}
