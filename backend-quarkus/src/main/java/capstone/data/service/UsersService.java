package capstone.data.service;



import capstone.controller.UserCredentials;
import capstone.core.user.UserRole;
import capstone.core.user.Users;

import java.util.List;

public interface UsersService {
    //TODO: Retirer cette méthode
    Boolean isInRepository(Users user);

    Boolean isInRepository(String username, String password);

    Users saveUser(Users user);

    Users saveTeacher(UserCredentials user);

    Users saveStudent(UserCredentials user);

    List<Users> findAll();

    Boolean changePassword(String username, String password);

    Users findByUsername(String user);

    Users findByToken(String token);

    void flush();

    Users updateUserRole(Users user, List<UserRole> role);
}
