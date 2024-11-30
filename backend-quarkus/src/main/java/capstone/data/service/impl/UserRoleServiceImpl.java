package capstone.data.service.impl;

import capstone.core.user.UserRole;
import capstone.data.repository.UserRoleRepository;
import capstone.data.service.UserRoleService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.util.List;

@Slf4j
@Service
public class UserRoleServiceImpl implements UserRoleService {

    private UserRoleRepository userRoleRepository;

    public UserRoleServiceImpl(UserRoleRepository userRoleRepository){
        this.userRoleRepository = userRoleRepository;
    }

    @Override
    public List<UserRole> findAll() {
        return userRoleRepository.findAll();
    }

    @Override
    public UserRole findByRole(String role) {
        if (role == null) {
            return null;
        }
        return userRoleRepository.findByRole(role);
    }

    @Override
    public UserRole saveRole(UserRole role) {
        if(role == null){
            return null;
        }
        if (userRoleRepository.findByRole(role.getRole()) != null) {
            return null;
        }
        return userRoleRepository.save(role);
    }
}
