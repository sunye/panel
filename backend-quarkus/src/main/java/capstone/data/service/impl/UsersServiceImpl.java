package capstone.data.service.impl;

import capstone.controller.credentials.UserCredentials;
import capstone.core.teachingunit.TeachingUnit;
import capstone.core.user.Student;
import capstone.core.user.Teacher;
import capstone.core.user.UserRole;
import capstone.core.user.Users;
import capstone.core.util.Constant;
import capstone.data.repository.TeachingUnitRepository;
import capstone.data.repository.UsersRepository;
import capstone.data.service.UserRoleService;
import capstone.data.service.UsersService;
import io.smallrye.jwt.build.Jwt;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import jakarta.transaction.Transactional;
import lombok.extern.slf4j.Slf4j;
import org.eclipse.microprofile.config.inject.ConfigProperty;

import java.io.IOException;
import java.security.PrivateKey;
import java.util.*;
import java.util.stream.Collectors;

@ApplicationScoped
@Slf4j
public class UsersServiceImpl implements UsersService {

    public static final String DEFAULT_PASSWORD = "default-password";
    private final UsersRepository usersRepository;
    private UserRoleService userRoleService;
    private final TeachingUnitRepository teachingUnitRepository;

    private static String mycle;
    @Inject
    @ConfigProperty(name = "jwt.issuer")
    private String issuer;

    /**
     * Constructor of a UserServiceImpl
     * @param usersRepository userRepository field
     */
    public UsersServiceImpl(UsersRepository usersRepository, TeachingUnitRepository teachingUnitRepository, UserRoleService userRoleService) {
        this.usersRepository = usersRepository;
        this.teachingUnitRepository = teachingUnitRepository;
        this.userRoleService = userRoleService;
        if (usersRepository.findByUsername("test") == null) {
            usersRepository.save(new Teacher("test", Constant.getSHA512SecurePassword("test"), "token"));
        }        
        teachingUnitRepository.save(new TeachingUnit("X22720","intitulé"));

        if (usersRepository.findByUsername("tient") == null) {
            UserCredentials userCred = new UserCredentials();
            userCred.setPassword("tient");
            userCred.setUsername("tient");
            userCred.setToken("glpat-oqQAiB7sZtWuNt3jTc9N");
            userCred.setNumber("210");
            saveTeacher(userCred);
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
            role = new UserRole("TEACHER");
            role = userRoleService.saveRole(role);
        }
        List<UserRole> roles = new ArrayList<>();
        roles.add(role);
        roles.add(roleADMIN);
        users.setRoles(roles);
        users = usersRepository.save(users);
        return users;
    }

    //TODO: Give STUDENT role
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

    @Transactional
    @Override
    public Boolean saveStudentsWithTeachingUnit(Collection<UserCredentials> users, String code) {
        TeachingUnit teachingUnit = teachingUnitRepository.findByCode(code);
        if(teachingUnit != null) {
            for (UserCredentials u : users) {
                // We create a new Student only if he does not have an account
                Users temp = findByUsername(u.getNumber());
                if(temp == null) {
                    // log.info(u.getUsername()+" "+u.getNumber());
                    u.setPassword(DEFAULT_PASSWORD);
                    // log.info("after: "+u.getUsername()+" "+u.getNumber());
                    saveStudent(u);
                    addUserToTeachingUnit(u.getUsername(), code);
                } else {
                    // log.info("temp: "+temp.getUsername()+" "+u.getUsername()+" "+u.getNumber());
                    temp.getTeachingUnits().add(teachingUnit);
                    usersRepository.save(temp);
                }
            }
            return true;
        } else {
            // TODO: throw exception
            return false;
        }
    }

    @Override
    public String generateToken(Users user) throws Exception {
        PrivateKey privateKey = Constant.getPrivateKey();
        Set<String> permissions = Arrays.stream(user.returnRoles())
                .collect(Collectors.toSet());

        return Jwt.issuer(issuer)
                .upn(user.getUsername())
                .groups(permissions)
                .expiresIn(3600)
                .sign(privateKey);
    }

    @Override
    public Boolean changeToken(String username, String token) {
        Users user = usersRepository.findByUsername(username);
        if(user != null ) {
            if (user instanceof Teacher teacher) {
                teacher.setToken(token);
                usersRepository.save(teacher);
                return true;
            }
            return false;
        }
        return false;
    }

    @Transactional
    @Override
    public Boolean addUserToTeachingUnit(String username, String code) {
        Users user = usersRepository.findByUsername(username);
        TeachingUnit teachingUnit = teachingUnitRepository.findByCode(code);

        if(user != null && teachingUnit != null) {
            Collection<Users> users = teachingUnit.getUsers();
            for(Users u : users) {
                if(u.getUsername().equals(username)) {
                    return false; // The user is already in the teaching unit so we don't have to add it
                }
            }
            user.getTeachingUnits().add(teachingUnit);
            teachingUnit.getUsers().add(user);

            usersRepository.save(user);
            teachingUnitRepository.save(teachingUnit);
            return true;
        }
        return false;
    }

    @Transactional
    @Override
    public Boolean suppUserFromTeachingUnit(String username, String code) {
        Users user = usersRepository.findByUsername(username);
        TeachingUnit teachingUnit = teachingUnitRepository.findByCode(code);

        if(user != null && teachingUnit != null) {
            Collection<Users> users = teachingUnit.getUsers();
            Collection<TeachingUnit> teachingUnits = user.getTeachingUnits();

            for(Users u : users) {
                if(u.getUsername().equals(username)) {
                    users.remove(u);
                    teachingUnits.remove(teachingUnit);
                }
            }
            teachingUnit.setUsers(users);
            user.setTeachingUnits(teachingUnits);

            usersRepository.save(user);
            teachingUnitRepository.save(teachingUnit);
            return true;
        }
        return false;
    }


    public Collection<TeachingUnit> getTeachingUnits(String username) {
        Users user = usersRepository.findByUsername(username);

        if(user != null) {
            return user.getTeachingUnits();
        } else {
            return null;
        }
    }


}
