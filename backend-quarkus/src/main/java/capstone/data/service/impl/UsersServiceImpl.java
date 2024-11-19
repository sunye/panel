package capstone.data.service.impl;


import capstone.controller.UserCredentials;
import capstone.core.user.Student;
import capstone.core.user.Teacher;
import capstone.core.user.Users;
import capstone.core.util.Constant;
import capstone.data.repository.UsersRepository;
import capstone.data.service.UsersService;
import jakarta.ws.rs.Path;
import lombok.extern.slf4j.Slf4j;

import java.util.List;
import java.util.Objects;

@Slf4j
@Path("/user")
public class UsersServiceImpl implements UsersService {
    private UsersRepository usersRepository;

    /**
     * Constructor of a UserServiceImpl
     * @param usersRepository userRepository field
     */
    public UsersServiceImpl(UsersRepository usersRepository){
        this.usersRepository = usersRepository;
        usersRepository.save(new Teacher("test", Constant.getSHA512SecurePassword("test"),"token"));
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
        return usersRepository.save(users);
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
     * Reset the password of a user to null
     * @param username username of a user in the repository
     * @return True if the password has been nullified, false otherwise
     */
    @Override
    public Boolean resetPassword(String username) {
        Users user = usersRepository.findByUsername(username);
        if(user!=null){
            user.setPassword(null);
            usersRepository.save(user);
            return true;
        }
        return false;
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
}
