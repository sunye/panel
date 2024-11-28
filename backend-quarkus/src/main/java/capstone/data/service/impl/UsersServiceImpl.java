package capstone.data.service.impl;


import capstone.controller.UserCredentials;
import capstone.core.user.Student;
import capstone.core.user.Teacher;
import capstone.core.user.UserRole;
import capstone.core.user.Users;
import capstone.core.util.Constant;
import capstone.data.repository.UsersRepository;
import capstone.data.service.UserRoleService;
import capstone.data.service.UsersService;
import jakarta.ws.rs.Path;
import lombok.extern.slf4j.Slf4j;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

@Slf4j
@Path("/user")
public class UsersServiceImpl implements UsersService {
    private UsersRepository usersRepository;
    private UserRoleService userRoleService;

    /**
     * Constructor of a UserServiceImpl
     * @param usersRepository userRepository field
     */
    public UsersServiceImpl(UsersRepository usersRepository, UserRoleService userRoleService){
        this.usersRepository = usersRepository;
        this.userRoleService = userRoleService;
        if (usersRepository.findByUsername("test") == null) {
            Users usersSaved = usersRepository.save(new Teacher("test", Constant.getSHA512SecurePassword("test"), "token"));
        }
    }


    /**
     * Check if a user is in the repository
     * @param user user to be checked
     * @return true if in, false otherwise
     */
    @Override
    public Boolean isInRepository(Users user) {
        Users userFind = findByUsername(user.getUsername());
//        log.info(user.getPassword());
//        if(userFind != null){
//            log.info(Constant.getSHA512SecurePassword(user.getPassword())+" et "+userFind.getPassword());
//        }
        return (userFind!=null && Objects.equals(Constant.getSHA512SecurePassword(user.getPassword()), userFind.getPassword()));
    }

    /**
     * Check if a user is in the repository
     * @param username, username of user to be checked
     * @param password, password of user to be checked
     * @return true if in, false otherwise
     */
    @Override
    public Boolean isInRepository(String username, String password) {
        Users userFind = findByUsername(username);
//        log.info(user.getPassword());
//        if(userFind != null){
//            log.info(Constant.getSHA512SecurePassword(user.getPassword())+" et "+userFind.getPassword());
//        }
        return (userFind!=null && Objects.equals(Constant.getSHA512SecurePassword(password), userFind.getPassword()));
    }

    /**
     * Store a user in the repository
     * @param user user to be stored
     * @return the user stored
     */
    @Override
    public Users saveUser(Users user) {
        if(Boolean.TRUE.equals(isInRepository(user))){
            return null;
        }

        user.setPassword(Constant.getSHA512SecurePassword(user.getPassword()));
        return usersRepository.save(user);
    }

    /**
     * Store a teacher in the repository
     * @param user teacher to be stored
     * @return the teacher stored
     */
    @Override
    public Users saveTeacher(UserCredentials user) {
        if(Boolean.TRUE.equals(isInRepository(user.getUsername(),user.getPassword()))){
            return null;
        }

        user.setPassword(Constant.getSHA512SecurePassword(user.getPassword()));
        Users users = new Teacher(user.getUsername(), user.getPassword(), user.getToken());
        UserRole role = userRoleService.findByRole("TEACHER");
        UserRole roleADMIN = userRoleService.findByRole("ADMIN");
        if (roleADMIN == null) {
            roleADMIN = new UserRole("ADMIN");
            roleADMIN = userRoleService.saveRole(roleADMIN);
        }
        if (role == null) {
            log.info("Le role n'existe pas");
            role = new UserRole("TEACHER");
            role = userRoleService.saveRole(role);
            log.info("Le role a ete cree et le voici ");
        }
        List<UserRole> roles = new ArrayList<>();
        roles.add(role);
        roles.add(roleADMIN);
        users.setRoles(roles);
        users = usersRepository.save(users);
        log.info("Le role existe bien et l'utilisateur est cree "+users.getUsername() + " "+users.getRoles());
        return users;
    }

    /**
     * Store a student in the repository
     * @param user student to be stored
     * @return the student stored
     */
    @Override
    public Users saveStudent(UserCredentials user) {
        if(Boolean.TRUE.equals(isInRepository(user.getUsername(),user.getPassword()))){
            return null;
        }

        user.setPassword(Constant.getSHA512SecurePassword(user.getPassword()));
        Users users = new Student(user.getUsername(), user.getPassword(), user.getNumber());
        return usersRepository.save(users);
    }

    /**
     * Retrieve all the users in the repository
     * @return A list composed of the users of the repository
     */
    @Override
    public List<Users> findAll() {
        return usersRepository.findAll();
    }

    /**
     * Set the password of a user with a new value
     * @param username username of a user in the repository
     * @param password new password to be set
     * @return True if the password has been set, false otherwise
     */
    @Override
    public Boolean changePassword(String username, String password) {
        Users user = usersRepository.findByUsername(username);
        if(user!=null){
            user.setPassword(Constant.getSHA512SecurePassword(password));
            usersRepository.save(user);
            return true;
        }
        return false;
    }

    /**
     * Find a user by his username
     * @param username username to be found
     * @return The user found, null if none
     */
    @Override
    public Users findByUsername(String username) {
        return usersRepository.findByUsername(username);
    }

    /**
     * Find a user by his token
     * @param token token to be found
     * @return The user found, null if none
     */
    @Override
    public Users findByToken(String token) {
        return usersRepository.findByToken(token);
    }

    /**
     * Flush the repository
     */
    @Override
    public void flush(){
        usersRepository.flush();
    }

    /**
     * Update the role of a user
     * @param user user to be updated
     * @param role new role to be set
     * @return The user updated
     */
    @Override
    public Users updateUserRole(Users user, List<UserRole> role){
        user.setRoles(role);
        usersRepository.save(user);
        return user;
    }
}
