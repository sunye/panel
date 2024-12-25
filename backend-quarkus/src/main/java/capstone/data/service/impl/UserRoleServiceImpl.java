package capstone.data.service.impl;

import capstone.core.user.UserRole;
import capstone.data.repository.UserRoleRepository;
import capstone.data.service.UserRoleService;
import capstone.data.service.exception.RoleNotFoundException;
import jakarta.enterprise.context.ApplicationScoped;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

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
        userRoleRepository.save(role);
        role = new UserRole(STUDENT_ROLE);
        userRoleRepository.save(role);
        role = new UserRole(ADMIN_ROLE);
        userRoleRepository.save(role);
    }

    @Override
    public List<UserRole> findAll() {
        return userRoleRepository.findAll();
    }

    @Override
    public UserRole findByRole(String role) throws RoleNotFoundException {
        UserRole userRole = userRoleRepository.findByRole(role);
        if(userRole == null) {
            throw new RoleNotFoundException(role);
        }
        return userRoleRepository.findByRole(role);
    }

    private Boolean exists(String roleName) {
        return userRoleRepository.findByRole(roleName) != null;
    }

    @Override
    public void saveRole(UserRole role) throws RoleNotFoundException {
       if(!exists(role.getRole()))
           userRoleRepository.save(role);
    }
}
