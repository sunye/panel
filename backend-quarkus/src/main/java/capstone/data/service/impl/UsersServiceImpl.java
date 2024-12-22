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
import capstone.data.service.exception.TeachingUnitNotFoundException;
import capstone.data.service.exception.UserNotFoundException;
import io.smallrye.jwt.build.Jwt;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import jakarta.transaction.Transactional;
import lombok.extern.slf4j.Slf4j;
import org.eclipse.microprofile.config.inject.ConfigProperty;
import org.h2.engine.User;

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



    @Override
    public Boolean checkPassword(String username, String password) throws UserNotFoundException {
        // TODO: Throw exception if username doesnt exists
        Users userFind = findByUsername(username);
        if(userFind == null) {
            throw new UserNotFoundException(username);
        }
        return (Objects.equals(Constant.getSHA512SecurePassword(password), userFind.getPassword()));
    }

    private Boolean existsByUsername(String username) {
        return usersRepository.findByUsername(username) != null;
    }

    @Override
    public void saveTeacher(UserCredentials user) {
        if(existsByUsername(user.getUsername())) {
            return;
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
        usersRepository.save(users);
    }

    @Override
    public void saveStudent(UserCredentials user) {
        if(existsByUsername(user.getUsername())) {
            return;
        }

        user.setPassword(Constant.getSHA512SecurePassword(user.getPassword()));
        Users users = new Student(user.getUsername(), user.getPassword(), user.getNumber());
        UserRole role = userRoleService.findByRole("STUDENT");
        if (role == null) {
            role = new UserRole("STUDENT");
            role = userRoleService.saveRole(role);
        }
        List<UserRole> roles = new ArrayList<>();
        roles.add(role);
        users.setRoles(roles);
        usersRepository.save(users);
    }


    @Override
    public List<Users> findAll() {
        return usersRepository.findAll();
    }

    @Override
    public void changePassword(String username, String newPassword) throws UserNotFoundException {
        if(!existsByUsername(username)) {
            throw new UserNotFoundException(username);
        }

        Users user = usersRepository.findByUsername(username);
        user.setPassword(Constant.getSHA512SecurePassword(newPassword));
        usersRepository.save(user);
    }


    @Override
    public Users findByUsername(String username) {
        return usersRepository.findByUsername(username);
    }

    @Override
    public Users findByToken(String token) {
        return usersRepository.findByToken(token);
    }

    @Override
    public void updateUserRole(String username, List<UserRole> roles) throws UserNotFoundException {
        if(!existsByUsername(username)) {
            throw new UserNotFoundException(username);
        }
        Users user = usersRepository.findByUsername(username);
        user.setRoles(roles);
        usersRepository.save(user);
    }

    @Transactional
    @Override
    public void saveStudentsWithTeachingUnit(Collection<UserCredentials> users, String code) throws TeachingUnitNotFoundException {
        //TODO: Au niveau du front envoyer un bon userCredentials ==> pour l'instant ils ont u username = NOM Prénom
        TeachingUnit teachingUnit = teachingUnitRepository.findByCode(code);
        if(teachingUnit == null) {
            throw new TeachingUnitNotFoundException(code);
        }

        for (UserCredentials u : users) {
            // We create a new Student only if he does not have an account
            Users existingUser = findByUsername(u.getNumber());
            if(existingUser == null) {
                u.setPassword(DEFAULT_PASSWORD);
                saveStudent(u);
                addUserToTeachingUnit(u.getUsername(), code);
            } else {
                existingUser.getTeachingUnits().add(teachingUnit);
                usersRepository.save(existingUser);
            }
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
    public void changeToken(String username, String newToken) throws UserNotFoundException {
        Users user = usersRepository.findByUsername(username);
        if(user == null) {
            throw new UserNotFoundException(username);
        }

        if (user instanceof Teacher teacher) {
            teacher.setToken(newToken);
            usersRepository.save(teacher);
        }
    }


    @Transactional
    @Override
    public void addUserToTeachingUnit(String username, String code) throws UserNotFoundException, TeachingUnitNotFoundException {
        Users user = usersRepository.findByUsername(username);
        TeachingUnit teachingUnit = teachingUnitRepository.findByCode(code);

        if(user == null) {
            throw new UserNotFoundException(username);
        }
        if(teachingUnit == null) {
            throw new TeachingUnitNotFoundException(code);
        }

        Collection<Users> users = teachingUnit.getUsers();
        for(Users u : users) {
            if(u.getUsername().equals(username)) {
                return; // The user is already in the teaching unit, so we don't have to add it
            }
        }
        user.getTeachingUnits().add(teachingUnit);
        teachingUnit.getUsers().add(user);

        usersRepository.save(user);
        teachingUnitRepository.save(teachingUnit);
    }

    @Transactional
    @Override
    public void removeUserFromTeachingUnit(String username, String code) throws UserNotFoundException, TeachingUnitNotFoundException {
        Users user = usersRepository.findByUsername(username);
        TeachingUnit teachingUnit = teachingUnitRepository.findByCode(code);

        if(user == null) {
            throw new UserNotFoundException(username);
        }
        if(teachingUnit == null) {
            throw new TeachingUnitNotFoundException(code);
        }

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
    }


    public Collection<TeachingUnit> getTeachingUnits(String username) throws UserNotFoundException{
        Users user = usersRepository.findByUsername(username);
        if(user == null) {
            throw new UserNotFoundException(username);
        }

        return user.getTeachingUnits();
    }
}
