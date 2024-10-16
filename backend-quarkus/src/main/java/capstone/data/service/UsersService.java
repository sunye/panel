package capstone.data.service;



import capstone.core.user.Users;

import java.util.List;

public interface UsersService {
    Boolean isInRepository(Users user);

    Users saveUser(Users user);

    List<Users> findAll();

    Boolean resetPassword(String username);

    Boolean changePassword(String username, String password);

    Users findByUserName(String user);

    Users findByToken(String token);

    void flush();
}
