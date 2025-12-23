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
    @Transactional
    public void init(){
        initializeUser();
        initializeTeachingUnitAndAddUserToThis();
    }

    @Transactional
    protected void initializeUser(){
        if (usersRepository.findByUsername("test") == null) {
            usersRepository.persist(new Student("test", "test-firstname", "test-lastname",Constant.getSHA512SecurePassword("test"), "EX3ODI"));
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

    @Transactional
    protected void initializeTeachingUnitAndAddUserToThis(){
        if(teachingUnitRepository.findByCode(CODE_UE) == null) {
            teachingUnitRepository.persist(new TeachingUnit(CODE_UE, "intitulé"));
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
    @Transactional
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

        usersRepository.persist(users);
        return users;
    }

    @Override
    @Transactional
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
        usersRepository.persist(users);
        return users;
    }


    @Override
    public List<Users> findAll() {
        return usersRepository.listAll();
    }

    @Override
    @Transactional
    public void changePassword(String username, String newPassword) throws UserNotFoundException {
        if(Boolean.FALSE.equals(existsByUsername(username))) {
            throw new UserNotFoundException(username);
        }

        Users user = usersRepository.findByUsername(username);
        user.setPassword(Constant.getSHA512SecurePassword(newPassword));
        usersRepository.persist(user);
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
        usersRepository.persist(user);
    }

    @Override
    @Transactional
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

            usersRepository.persist(studentToSave);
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
    @Transactional
    public void changeToken(String username, String newToken) throws UserNotFoundException {
        Users user = usersRepository.findByUsername(username);
        if(user == null) {
            throw new UserNotFoundException(username);
        }

        if (user instanceof Teacher teacher) {
            // store gitlab token in the unified gitlabToken field on Users
            teacher.setGitlabToken(newToken);
            usersRepository.persist(teacher);
        }
    }

    @Override
    @Transactional
    public void updateGitLabToken(String username, String gitlabToken, String gitlabUsername) throws UserNotFoundException {
        Users user = usersRepository.findByUsername(username);
        if(user == null) {
            throw new UserNotFoundException(username);
        }

        user.setGitlabToken(gitlabToken);
        user.setGitlabUsername(gitlabUsername);
        usersRepository.persist(user);
        log.info("GitLab token updated for user: " + username);
    }

    @Override
    public Users findUserByUsername(String username) throws UserNotFoundException {
        Users user = usersRepository.findByUsername(username);
        if(user == null) {
            throw new UserNotFoundException(username);
        }
        return user;
    }


    @Override
    @Transactional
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

        usersRepository.persist(user);
        teachingUnitRepository.persist(teachingUnit);
    }

    @Override
    @Transactional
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
        usersRepository.persist(user);
        teachingUnitRepository.persist(teachingUnit);
    }




    public Collection<TeachingUnit> getTeachingUnits(String username) throws UserNotFoundException{
        Users user = usersRepository.findByUsername(username);
        if(user == null) {
            throw new UserNotFoundException(username);
        }

        return user.getTeachingUnits();
    }
}
