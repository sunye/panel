package capstone.core.service.impl;

import capstone.controller.credentials.UserCredentials;
import capstone.core.service.UserRoleService;
import capstone.core.service.UsersService;
import capstone.core.service.exception.teachingunit.TeachingUnitNotFoundException;
import capstone.core.service.exception.user.UserNotFoundException;
import capstone.core.service.exception.user.UsernameAlreadyExistsException;
import capstone.core.entity.teachingunit.TeachingUnit;
import capstone.core.entity.user.Student;
import capstone.core.entity.user.Teacher;
import capstone.core.entity.user.UserRole;
import capstone.core.entity.user.Users;
import capstone.core.util.Constant;
import capstone.data.repository.TeachingUnitRepository;
import capstone.data.repository.UsersRepository;
import io.smallrye.jwt.build.Jwt;
import jakarta.annotation.PostConstruct;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import jakarta.transaction.Transactional;
import lombok.extern.slf4j.Slf4j;
import org.eclipse.microprofile.config.inject.ConfigProperty;

import java.security.PrivateKey;
import java.util.*;
import java.util.stream.Collectors;

@ApplicationScoped
@Slf4j
public class UsersServiceImpl implements UsersService {

    public static final String DEFAULT_PASSWORD = "default-password";
    public static final String CODE_UE = "X22720";
    public static final String ADMIN = "admin";
    private final UsersRepository usersRepository;
    private final UserRoleService userRoleService;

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

    }

    @PostConstruct
    public void init(){
        initializeUser();
        initializeTeachingUnitAndAddUserToThis();
    }

    private void initializeUser(){
        if (usersRepository.findByUsername("test") == null) {
            usersRepository.save(new Student("test", "test-firstname", "test-lastname",Constant.getSHA512SecurePassword("test"), "EX3ODI"));
        }
        if (usersRepository.findByUsername(ADMIN) == null) {
            UserCredentials userCred = new UserCredentials();
            userCred.setPassword(ADMIN);
            userCred.setUsername(ADMIN);
            userCred.setToken("glpat-oqQAiB7sZtWuNt3jTc9N");
            userCred.setNumber("210");
            saveTeacher(userCred);
        }
    }

    private void initializeTeachingUnitAndAddUserToThis(){
        if(teachingUnitRepository.findByCode(CODE_UE) == null) {
            teachingUnitRepository.save(new TeachingUnit(CODE_UE, "intitulé"));
        }
        if (usersRepository.findByUsername("test") != null)
            addUserToTeachingUnit("test", CODE_UE);
    }

    @Override
    public Boolean checkPassword(String username, String password) throws UserNotFoundException {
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
    public Users saveTeacher(UserCredentials user) throws UsernameAlreadyExistsException {
        if(Boolean.TRUE.equals(existsByUsername(user.getUsername()))) {
            throw new UsernameAlreadyExistsException(user.getUsername());
        }

        user.setPassword(Constant.getSHA512SecurePassword(user.getPassword()));
        Users users = new Teacher(user.getUsername(), user.getFirstname(), user.getLastname(), user.getPassword(), user.getToken());

        UserRole role = userRoleService.findByRole(UserRoleServiceImpl.TEACHER_ROLE);
        UserRole roleADMIN = userRoleService.findByRole(UserRoleServiceImpl.ADMIN_ROLE);
        List<UserRole> roles = new ArrayList<>();
        roles.add(role);
        roles.add(roleADMIN);
        users.setRoles(roles);

        return usersRepository.save(users);
    }

    @Override
    public Users saveStudent(UserCredentials user) {
        if(Boolean.TRUE.equals(existsByUsername(user.getUsername()))) {
            throw new UsernameAlreadyExistsException(user.getUsername());
        }

        user.setPassword(Constant.getSHA512SecurePassword(user.getPassword()));
        Users users = new Student(user.getUsername(), user.getFirstname(), user.getLastname(), user.getPassword(), user.getNumber());
        UserRole role = userRoleService.findByRole(UserRoleServiceImpl.STUDENT_ROLE);
        List<UserRole> roles = new ArrayList<>();
        roles.add(role);
        users.setRoles(roles);
        return usersRepository.save(users);
    }


    @Override
    public List<Users> findAll() {
        return usersRepository.findAll();
    }

    @Override
    public void changePassword(String username, String newPassword) throws UserNotFoundException {
        if(Boolean.FALSE.equals(existsByUsername(username))) {
            throw new UserNotFoundException(username);
        }

        Users user = usersRepository.findByUsername(username);
        user.setPassword(Constant.getSHA512SecurePassword(newPassword));
        usersRepository.save(user);
    }


    @Override
    public Users findByUsername(String username) throws UserNotFoundException {
        if (Boolean.FALSE.equals(existsByUsername(username))) {
            throw new UserNotFoundException(username);
        }
        return usersRepository.findByUsername(username);
    }

    @Override
    public Users findByToken(String token) {
        return usersRepository.findByToken(token);
    }

    @Override
    public void updateUserRole(String username, List<UserRole> roles) throws UserNotFoundException {
        if(Boolean.FALSE.equals(existsByUsername(username))) {
            throw new UserNotFoundException(username);
        }
        Users user = usersRepository.findByUsername(username);
        user.setRoles(roles);
        usersRepository.save(user);
    }

    @Transactional
    @Override
    public void saveStudentsWithTeachingUnit(Collection<UserCredentials> users, String code) throws TeachingUnitNotFoundException {
        TeachingUnit teachingUnit = teachingUnitRepository.findByCode(code);
        if(teachingUnit == null) {
            throw new TeachingUnitNotFoundException(code);
        }

        for (UserCredentials u : users) {
            u.setPassword(DEFAULT_PASSWORD);
            // If the user already exists, we don't add it, and we continue to the next one
            if (Boolean.TRUE.equals(existsByUsername(u.getUsername()))) {
                continue;
            }
            Users studentToSave = saveStudent(u);
            if(!studentToSave.getTeachingUnits().contains(teachingUnit)) {
                studentToSave.getTeachingUnits().add(teachingUnit);
            }

            usersRepository.save(studentToSave);
        }
    }

    @Override
    public String generateJwtToken(Users user) throws Exception {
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

        if (user == null) {
            throw new UserNotFoundException(username);
        }
        if (teachingUnit == null) {
            throw new TeachingUnitNotFoundException(code);
        }

        Collection<Users> users = teachingUnit.getUsers();
        Collection<TeachingUnit> teachingUnits = user.getTeachingUnits();

        //Pourquoi ne pas faire une seule fois remove if ? pour que les deux relations soient delete et pareil pour add
        users.removeIf(u -> u.getUsername().equals(username));
        teachingUnits.removeIf(tu -> tu.getCode().equals(code));

        teachingUnit.setUsers(users);
        user.setTeachingUnits(teachingUnits);

        // Sauvegarde des modifications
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
