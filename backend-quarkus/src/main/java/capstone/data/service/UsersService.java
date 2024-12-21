package capstone.data.service;



import capstone.controller.credentials.UserCredentials;
import capstone.core.user.Users;
import capstone.core.teachingunit.TeachingUnit;
import capstone.core.user.UserRole;
import java.util.Collection;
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

    Boolean addUserToTeachingUnit(String username, String code);
    
    Boolean suppUserFromTeachingUnit(String username, String code);

    Collection<TeachingUnit> getTeachingUnits(String username);

    Users updateUserRole(Users user, List<UserRole> role);

    Boolean saveStudentsWithTeachingUnit(Collection<UserCredentials> users, String code);

    String generateToken(Users user) throws Exception;

    Boolean changeToken(String username, String token);
}
