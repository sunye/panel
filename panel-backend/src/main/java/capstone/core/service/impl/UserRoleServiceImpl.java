package capstone.core.service.impl;

import capstone.core.entity.user.UserRole;
import capstone.data.repository.UserRoleRepository;
import capstone.core.service.UserRoleService;
import capstone.core.service.exception.RoleNotFoundException;
import jakarta.enterprise.context.ApplicationScoped;
import lombok.extern.slf4j.Slf4j;

import java.util.List;


@ApplicationScoped
@Slf4j
public class UserRoleServiceImpl implements UserRoleService {

    private UserRoleRepository userRoleRepository;

    public static String ADMIN_ROLE = "ADMIN";
    public static String TEACHER_ROLE = "TEACHER";
    public static String STUDENT_ROLE = "STUDENT";

    public UserRoleServiceImpl(UserRoleRepository userRoleRepository){
        this.userRoleRepository = userRoleRepository;
        UserRole role = new UserRole(TEACHER_ROLE);
        saveRole(role);
        role = new UserRole(STUDENT_ROLE);
        saveRole(role);
        role = new UserRole(ADMIN_ROLE);
        saveRole(role);
    }


    private Boolean exists(String roleName) {
        return userRoleRepository.findByRole(roleName) != null;
    }

    @Override
    public List<UserRole> findAll() {
        return userRoleRepository.listAll();
    }


    @Override
    public UserRole findByRole(String role) throws RoleNotFoundException {
        if(!exists(role)) {
            throw new RoleNotFoundException(role);
        }
        return userRoleRepository.findByRole(role);
    }

    @Override
    public void saveRole(UserRole role) {
       if(!exists(role.getRole()))
           userRoleRepository.persist(role);
    }
}
