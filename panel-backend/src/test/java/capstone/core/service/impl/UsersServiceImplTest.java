package capstone.core.service.impl;

import capstone.controller.credentials.UserCredentials;
import capstone.core.entity.teachingunit.TeachingUnit;
import capstone.core.entity.user.Student;
import capstone.core.entity.user.Teacher;
import capstone.core.entity.user.UserRole;
import capstone.core.entity.user.Users;
import capstone.core.service.UserRoleService;
import capstone.core.service.exception.teachingunit.TeachingUnitNotFoundException;
import capstone.core.service.exception.user.UserNotFoundException;
import capstone.core.service.exception.user.UsernameAlreadyExistsException;
import capstone.core.util.Constant;
import capstone.data.repository.TeachingUnitRepository;
import capstone.data.repository.UsersRepository;
import io.smallrye.jwt.build.Jwt;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;

import java.security.PrivateKey;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collection;
import java.util.List;
import java.util.stream.Collectors;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

public class UsersServiceImplTest {
    @Mock
    UsersRepository usersRepository;

    @Mock
    TeachingUnitRepository teachingUnitRepository;

    @Mock
    UserRoleService userRoleService;

    @InjectMocks
    UsersServiceImpl usersService;

    private UserCredentials userCredentials;
    private UserRole teacherRole;
    private UserRole adminRole;
    private UserRole studentRole;
    private Users teacher;
    private Users student;
    private PrivateKey privateKey;

    @BeforeEach
    void setUp() {
        MockitoAnnotations.openMocks(this);
        userCredentials = new UserCredentials("Teacher", "test", "test","password", "token", "", new ArrayList<>());
        teacherRole = new UserRole(UserRoleServiceImpl.TEACHER_ROLE);
        adminRole = new UserRole(UserRoleServiceImpl.ADMIN_ROLE);
        studentRole = new UserRole(UserRoleServiceImpl.STUDENT_ROLE);
        teacher = new Teacher("Teacher", "test", "test", Constant.getSHA512SecurePassword("password"), "token");
        student = new Student("Student", "test", "test", Constant.getSHA512SecurePassword("password"), "123456");
    }

    @Test
    void checkPassword_ReturnsTrue_WhenValidPassword() {
        String username = "testUser";
        String password = "password";
        String hashedPassword = Constant.getSHA512SecurePassword("password");
        Users user = new Teacher(username, "Test", "User", hashedPassword, "token");
        when(usersRepository.findByUsername(username)).thenReturn(user);

        Boolean result = usersService.checkPassword(username, password);

        assertTrue(result);

        verify(usersRepository, times(2)).findByUsername(username);
    }

    @Test
    void testCheckPassword_ReturnFalse_WhenInvalidPassword() {
        String username = "testUser";
        String password = "password";
        String hashedPassword = Constant.getSHA512SecurePassword(password);
        Users user = new Teacher(username, "Test", "User", hashedPassword, "token");
        when(usersRepository.findByUsername(username)).thenReturn(user);

        Boolean result = usersService.checkPassword(username, "invalidPassword");
        assertFalse(result);

        verify(usersRepository, times(2)).findByUsername(username);
    }

    @Test
    void testCheckPassword_ThrowException_WhenUserNotFound() {

        String username = "BadUser";

        when(usersRepository.findByUsername(username)).thenReturn(null);

        assertThrows(UserNotFoundException.class, () -> {
            usersService.checkPassword(username, "password");
        });

        verify(usersRepository, times(1)).findByUsername(username);
    }

    @Test
    void testSaveTeacher_ReturnGood_WhenTeacherNotFound() throws UsernameAlreadyExistsException {
        when(usersRepository.findByUsername("Teacher")).thenReturn(null);
        when(userRoleService.findByRole(UserRoleServiceImpl.TEACHER_ROLE)).thenReturn(teacherRole);
        when(userRoleService.findByRole(UserRoleServiceImpl.ADMIN_ROLE)).thenReturn(adminRole);

        doNothing().when(usersRepository).persist(any(Teacher.class));

        Users savedUser = usersService.saveTeacher(userCredentials);

        Teacher teacher = (Teacher) savedUser;

        assertNotNull(savedUser);
        assertEquals("Teacher", savedUser.getUsername());
        assertEquals(Constant.getSHA512SecurePassword("password"), savedUser.getPassword());
        assertEquals("test", savedUser.getFirstname());
        assertEquals("test", savedUser.getLastname());
        assertEquals("token", teacher.getToken());
        assertEquals(2, savedUser.getRoles().size());
        assertTrue(savedUser.getRoles().contains(teacherRole));
        assertTrue(savedUser.getRoles().contains(adminRole));

        verify(userRoleService).findByRole(UserRoleServiceImpl.TEACHER_ROLE);
        verify(userRoleService).findByRole(UserRoleServiceImpl.ADMIN_ROLE);
        verify(usersRepository).persist(any(Teacher.class));
    }


    @Test
    void testSaveTeacher_ThrowException_WhenTeacherAlreadyExists() {

        when(usersRepository.findByUsername("Teacher")).thenReturn(teacher);

        assertThrows(UsernameAlreadyExistsException.class, () -> {
            usersService.saveTeacher(userCredentials);
        });

        verify(usersRepository).findByUsername("Teacher");
        verify(userRoleService, never()).findByRole(anyString());
        verify(usersRepository, never()).persist(any(Teacher.class));
    }

    @Test
    void testSaveStudent_ReturnGood_WhenStudentNotFound(){
        userCredentials.setUsername("Student");
        userCredentials.setToken("");
        userCredentials.setNumber("123456");
        when(usersRepository.findByUsername("Student")).thenReturn(null);
        when(userRoleService.findByRole(UserRoleServiceImpl.STUDENT_ROLE)).thenReturn(studentRole);

        doNothing().when(usersRepository).persist(any(Student.class));

        Users savedUser = usersService.saveStudent(userCredentials);

        Student student = (Student) savedUser;

        assertNotNull(student);
        assertEquals("Student", student.getUsername());
        assertEquals(Constant.getSHA512SecurePassword("password"), student.getPassword());
        assertEquals("test", student.getFirstname());
        assertEquals("test", student.getLastname());
        assertEquals("123456", student.getNumber());
        assertEquals(1, student.getRoles().size());
        assertTrue(student.getRoles().contains(studentRole));

        verify(userRoleService).findByRole(UserRoleServiceImpl.STUDENT_ROLE);
        verify(usersRepository).persist(any(Student.class));

    }

    @Test
    void testSaveStudent_ThrowException_WhenStudentAlreadyExists(){
        userCredentials.setUsername("Student");
        when(usersRepository.findByUsername("Student")).thenReturn(new Student("Student", "test", "test", Constant.getSHA512SecurePassword("password"), "123456"));

        assertThrows(UsernameAlreadyExistsException.class, () -> {
            usersService.saveStudent(userCredentials);
        });

        verify(usersRepository).findByUsername("Student");
        verify(userRoleService, never()).findByRole(anyString());
        verify(usersRepository, never()).persist(any(Student.class));
    }

    @Test
    void testFindAll_ReturnListOfUsers_WhenUsersExist(){
        Users user2 = new Student("Student", "test", "test", Constant.getSHA512SecurePassword("password"), "123456");
        List<Users> usersList = List.of(teacher, user2);
        when(usersRepository.listAll()).thenReturn(usersList);

        List<Users> users = usersService.findAll();

        assertNotNull(users);
        assertEquals(2, users.size());
        assertTrue(users.contains(teacher));
        assertTrue(users.contains(user2));
        assertFalse(users.contains(new Teacher("TeacherFalse", "test", "test", Constant.getSHA512SecurePassword("password"), "token")));

        verify(usersRepository).listAll();
    }

    @Test
    void testChangePassword_ReturnSuccess_WhenUserExists(){
        String username = "Teacher";
        String password = "password";
        String newPassword = "newPassword";
        when(usersRepository.findByUsername(username)).thenReturn(teacher);

        usersService.changePassword(username, newPassword);

        assertEquals(Constant.getSHA512SecurePassword(newPassword), teacher.getPassword());
        assertNotEquals(Constant.getSHA512SecurePassword(password), teacher.getPassword());

        verify(usersRepository, times(2)).findByUsername(username);

    }

    @Test
    void testChangePassword_ThrowException_WhenUserNotFound(){
        String username = "BadUser";
        String newPassword = "newPassword";
        when(usersRepository.findByUsername(username)).thenReturn(null);

        assertThrows(UserNotFoundException.class, () -> {
            usersService.changePassword(username, newPassword);
        });

        verify(usersRepository, times(1)).findByUsername(username);
    }

    @Test
    void testFindByUsername_ReturnUser_WhenUserExists(){
        String username = userCredentials.getUsername();
        when(usersRepository.findByUsername(username)).thenReturn(teacher);

        Users foundUser = usersService.findByUsername(username);

        assertNotNull(foundUser);
        assertEquals(teacher, foundUser);

        verify(usersRepository, times(2)).findByUsername(username);
    }

    @Test
    void testFindByUsername_ThrowException_WhenUserNotFound(){
        String username = "BadUser";
        when(usersRepository.findByUsername(username)).thenReturn(null);

        assertThrows(UserNotFoundException.class, () -> {
            usersService.findByUsername(username);
        });

        verify(usersRepository).findByUsername(username);
    }

    @Test
    void testFindByToken_ReturnUser_WhenUserExists(){
        String token = userCredentials.getToken();
        when(usersRepository.findByToken(token)).thenReturn(teacher);

        Users foundUser = usersService.findByToken(token);

        assertNotNull(foundUser);
        assertEquals(teacher, foundUser);
        assertEquals(token, ((Teacher) foundUser).getToken());

        verify(usersRepository, times(1)).findByToken(token);
    }

    @Test
    void testFindByToken_ReturnNull_WhenUserNotFound(){
        String token = userCredentials.getToken();
        when(usersRepository.findByToken(token)).thenReturn(null);
        Users foundUser = usersService.findByToken(token);
        assertNull(foundUser);
        verify(usersRepository, times(1)).findByToken(token);
    }

    @Test
    void testUpdateUserRole_Success_WhenUserExists(){
        String username = teacher.getUsername();
        List<UserRole> roles = new ArrayList<>();
        roles.add(teacherRole);
        roles.add(adminRole);
        teacher.setRoles(roles);
        when(usersRepository.findByUsername(username)).thenReturn(teacher);

        usersService.updateUserRole(username, roles);

        assertEquals(2, teacher.getRoles().size());
        assertTrue(teacher.getRoles().contains(teacherRole));
        assertTrue(teacher.getRoles().contains(adminRole));
        assertFalse(teacher.getRoles().contains(studentRole));

        verify(usersRepository, times(2)).findByUsername(username);

    }

    @Test
    void testUpdateUserRole_ThrowException_WhenUserNotFound(){
        String username = "BadUser";
        List<UserRole> roles = new ArrayList<>();
        roles.add(teacherRole);
        roles.add(adminRole);
        when(usersRepository.findByUsername(username)).thenReturn(null);

        assertThrows(UserNotFoundException.class, () -> {
            usersService.updateUserRole(username, roles);
        });

        verify(usersRepository, times(1)).findByUsername(username);
    }

    @Test
    void testSaveStudentWithTeachingUnit_Success_WhenStudentNotRegisterYetAndTeachingUnitExist(){
        String default_password = "password";
        Collection<UserCredentials> students = new ArrayList<>();
        userCredentials.setUsername("Student");
        userCredentials.setToken("");
        userCredentials.setNumber("2345");
        students.add(userCredentials);
        UserCredentials userCredentials2 = new UserCredentials("Student2", "test", "test", default_password, "", "123457", new ArrayList<>());
        students.add(userCredentials2);
        TeachingUnit teachingUnit = new TeachingUnit("XE2047", "UE");
        String codeUE = "XE2047";
        when(teachingUnitRepository.findByCode(codeUE)).thenReturn(teachingUnit);
        when(usersRepository.findByUsername("Student")).thenReturn(null);
        when(usersRepository.findByUsername("Student2")).thenReturn(null);
        when(userRoleService.findByRole(UserRoleServiceImpl.STUDENT_ROLE)).thenReturn(studentRole);

        doNothing().when(usersRepository).persist(any(Student.class));

        usersService.saveStudentsWithTeachingUnit(students, codeUE);

        verify(teachingUnitRepository).findByCode(codeUE);
        verify(usersRepository, times(2)).findByUsername("Student");
        verify(usersRepository, times(2)).findByUsername("Student2");
        verify(userRoleService, times(2)).findByRole(UserRoleServiceImpl.STUDENT_ROLE);

    }

    @Test
    void testSaveStudentWithTeachingUnit_PartialAdd_WhenStudentAlreadyExists() {
        String default_password = "password";
        Collection<UserCredentials> students = new ArrayList<>();
        userCredentials.setUsername("Student");
        userCredentials.setToken("");
        userCredentials.setNumber("2345");
        students.add(userCredentials);
        UserCredentials userCredentials2 = new UserCredentials("Student2", "test", "test", default_password, "", "123457", new ArrayList<>());
        students.add(userCredentials2);
        TeachingUnit teachingUnit = new TeachingUnit("XE2047", "UE");
        String codeUE = "XE2047";
        when(teachingUnitRepository.findByCode(codeUE)).thenReturn(teachingUnit);
        when(usersRepository.findByUsername("Student")).thenReturn(student);
        when(usersRepository.findByUsername("Student2")).thenReturn(null);
        when(userRoleService.findByRole(UserRoleServiceImpl.STUDENT_ROLE)).thenReturn(studentRole);

        doNothing().when(usersRepository).persist(any(Student.class));

        usersService.saveStudentsWithTeachingUnit(students, codeUE);


        verify(teachingUnitRepository).findByCode(codeUE);
        verify(usersRepository, times(1)).findByUsername("Student");
        verify(usersRepository, times(2)).findByUsername("Student2");
        verify(userRoleService, times(1)).findByRole(UserRoleServiceImpl.STUDENT_ROLE);
    }

    @Test
    void testSaveStudentWithTeachingUnit_NoAdd_WhenAllStudentExist(){
        Collection<UserCredentials> students = new ArrayList<>();
        userCredentials.setUsername("Student");
        userCredentials.setToken("");
        userCredentials.setNumber("2345");
        students.add(userCredentials);
        UserCredentials userCredentials2 = new UserCredentials("Student2", "test", "test", "password", "", "123457", new ArrayList<>());
        students.add(userCredentials2);

        TeachingUnit teachingUnit = new TeachingUnit("XE2047", "UE");
        String codeUE = "XE2047";
        when(teachingUnitRepository.findByCode(codeUE)).thenReturn(teachingUnit);
        when(usersRepository.findByUsername("Student")).thenReturn(student);
        when(usersRepository.findByUsername("Student2")).thenReturn(new Student("Student2", "test", "test", Constant.getSHA512SecurePassword("password"), "123457"));
        when(userRoleService.findByRole(UserRoleServiceImpl.STUDENT_ROLE)).thenReturn(studentRole);

        usersService.saveStudentsWithTeachingUnit(students, codeUE);

        verify(teachingUnitRepository).findByCode(codeUE);
        verify(usersRepository, times(1)).findByUsername("Student");
        verify(usersRepository, times(1)).findByUsername("Student2");
        verify(userRoleService, never()).findByRole(UserRoleServiceImpl.STUDENT_ROLE);

    }

    @Test
    void testSaveStudentWithTeachingUnit_ThrowException_WhenTeachingUnitNotFound(){
        TeachingUnit teachingUnit = new TeachingUnit("XE2047", "UE");
        String codeUE = "XE2047";
        when(teachingUnitRepository.findByCode(codeUE)).thenReturn(null);

        assertThrows(TeachingUnitNotFoundException.class, () -> {
            usersService.saveStudentsWithTeachingUnit(new ArrayList<>(), codeUE);
        });

        verify(teachingUnitRepository).findByCode(codeUE);
    }

    @Test
    void testChangeToken_Success_WhenUserExists() {
        String username = teacher.getUsername();
        String token = "newToken";
        when(usersRepository.findByUsername(username)).thenReturn(teacher);

        usersService.changeToken(username, token);

        assertEquals(token, ((Teacher) teacher).getToken());

        verify(usersRepository, times(1)).findByUsername(username);

    }

    @Test
    void testChangeToken_ThrowException_WhenUserNotFound() {
        String username = "BadUser";
        String token = "newToken";
        when(usersRepository.findByUsername(username)).thenReturn(null);

        assertThrows(UserNotFoundException.class, () -> {
            usersService.changeToken(username, token);
        });

        verify(usersRepository).findByUsername("BadUser");
    }

    @Test
    void testAddUserToTeachingUnit_Success_WhenUserAndTeachingUnitExist() {
        String username = teacher.getUsername();
        String codeUE = "XE2047";
        TeachingUnit teachingUnit = new TeachingUnit(codeUE, "UE");
        TeachingUnit fakeTeachingUnit = new TeachingUnit("XE2048", "UE2");

        assertFalse(teacher.getTeachingUnits().contains(teachingUnit));

        when(teachingUnitRepository.findByCode(codeUE)).thenReturn(teachingUnit);
        when(usersRepository.findByUsername(username)).thenReturn(teacher);

        usersService.addUserToTeachingUnit(username, codeUE);

        assertTrue(teacher.getTeachingUnits().contains(teachingUnit));
        assertFalse(teacher.getTeachingUnits().contains(fakeTeachingUnit));

        verify(teachingUnitRepository).findByCode(codeUE);
        verify(usersRepository).findByUsername(username);
    }

    @Test
    void testAddUserToTeaching_ThrowException_WhenTeachingUnitNotFound(){
        String username = teacher.getUsername();
        String codeUE = "XE2047";
        when(usersRepository.findByUsername(username)).thenReturn(teacher);
        when(teachingUnitRepository.findByCode(codeUE)).thenReturn(null);

        assertThrows(TeachingUnitNotFoundException.class, () -> {
            usersService.addUserToTeachingUnit(username, codeUE);
        });

        verify(teachingUnitRepository).findByCode(codeUE);
        verify(usersRepository).findByUsername(username);
    }

    @Test
    void testAddUserToTeaching_ThrowException_WhenUserNotFound(){
        String username = "BadUser";
        String codeUE = "XE2047";
        TeachingUnit teachingUnit = new TeachingUnit(codeUE, "UE");

        when(teachingUnitRepository.findByCode(codeUE)).thenReturn(teachingUnit);
        when(usersRepository.findByUsername(username)).thenReturn(null);

        assertThrows(UserNotFoundException.class, () -> {
            usersService.addUserToTeachingUnit(username, codeUE);
        });

        verify(usersRepository).findByUsername(username);
    }

    @Test
    void testAddUserToTeaching_NoThing_WhenUserHasAlreadyTU(){
        String codeUE = "XE2047";
        TeachingUnit teachingUnit = new TeachingUnit(codeUE, "UE");

        assertFalse(teachingUnit.getUsers().contains(teacher));

        teachingUnit.setUsers(List.of(teacher));

        when(teachingUnitRepository.findByCode(codeUE)).thenReturn(teachingUnit);
        when(usersRepository.findByUsername(teacher.getUsername())).thenReturn(teacher);

        usersService.addUserToTeachingUnit(teacher.getUsername(), codeUE);

        assertTrue(teachingUnit.getUsers().contains(teacher));

        verify(teachingUnitRepository).findByCode(codeUE);
        verify(usersRepository).findByUsername(teacher.getUsername());

    }

    @Test
    void testRemoveUserFromTeachingUnit_Success_WhenUserAndTeachingUnitExist() {
        String username = teacher.getUsername();
        String codeUE = "XE2047";
        TeachingUnit teachingUnit = new TeachingUnit(codeUE, "UE");
        TeachingUnit teachingUnit1 = new TeachingUnit("XE274","UE2");

        teachingUnit.getUsers().add(teacher);
        teachingUnit1.getUsers().add(teacher);
        teacher.getTeachingUnits().add(teachingUnit);
        teacher.getTeachingUnits().add(teachingUnit1);

        assertTrue(teachingUnit.getUsers().contains(teacher));
        assertTrue(teachingUnit1.getUsers().contains(teacher));

        when(teachingUnitRepository.findByCode(codeUE)).thenReturn(teachingUnit);
        when(usersRepository.findByUsername(username)).thenReturn(teacher);

        usersService.removeUserFromTeachingUnit(username, codeUE);

        assertFalse(teacher.getTeachingUnits().contains(teachingUnit));
        assertFalse(teachingUnit.getUsers().contains(teacher));
        assertTrue(teacher.getTeachingUnits().contains(teachingUnit1));
        assertTrue(teachingUnit1.getUsers().contains(teacher));

        verify(teachingUnitRepository).findByCode(codeUE);
        verify(usersRepository).findByUsername(username);
    }

    @Test
    void testRemoveUserFromTeachingUnit_ThrowException_WhenTeachingUnitNotFound(){
        String username = teacher.getUsername();
        String codeUE = "XE2047";
        TeachingUnit teachingUnit = new TeachingUnit(codeUE, "UE");
        teachingUnit.getUsers().add(teacher);
        when(teachingUnitRepository.findByCode(codeUE)).thenReturn(null);
        when(usersRepository.findByUsername(username)).thenReturn(teacher);

        assertThrows(TeachingUnitNotFoundException.class, () -> {
            usersService.removeUserFromTeachingUnit(username, codeUE);
        });

        assertTrue(teachingUnit.getUsers().contains(teacher));

        verify(teachingUnitRepository).findByCode(codeUE);
        verify(usersRepository).findByUsername(username);
    }

    @Test
    void testRemoveUserFromTeachingUnit_ThrowException_WhenUserNotFound(){
        String username = "BadUser";
        String codeUE = "XE2047";
        TeachingUnit teachingUnit = new TeachingUnit(codeUE, "UE");
        teachingUnit.getUsers().add(teacher);
        when(teachingUnitRepository.findByCode(codeUE)).thenReturn(teachingUnit);
        when(usersRepository.findByUsername(username)).thenReturn(null);

        assertThrows(UserNotFoundException.class, () -> {
            usersService.removeUserFromTeachingUnit(username, codeUE);
        });

        assertTrue(teachingUnit.getUsers().contains(teacher));

        verify(usersRepository).findByUsername(username);

    }

    @Test
    void testGetTeachingUnits_Success_WhenUserFound(){

        TeachingUnit teachingUnit = new TeachingUnit("XE2047", "UE");
        teachingUnit.getUsers().add(teacher);
        teacher.getTeachingUnits().add(teachingUnit);
        when(usersRepository.findByUsername(teacher.getUsername())).thenReturn(teacher);
        Collection<TeachingUnit> units = usersService.getTeachingUnits(teacher.getUsername());

        assertTrue(units.contains(teachingUnit));
        assertTrue(teacher.getTeachingUnits().contains(teachingUnit));
        assertTrue(teachingUnit.getUsers().contains(teacher));
        assertTrue(units.stream().map(TeachingUnit::getCode).toList().contains("XE2047"));

        verify(usersRepository).findByUsername(teacher.getUsername());
    }

    @Test
    void testGetTeachingUnits_ThrowException_WhenUserNotFound(){
        String username = "BadUser";
        when(usersRepository.findByUsername(username)).thenReturn(null);

        assertThrows(UserNotFoundException.class, () -> {
            usersService.getTeachingUnits(username);
        });

        verify(usersRepository).findByUsername(username);
    }

    @Test
    void testInitializeUser_Success_WhenUserDoesNotExist() {
        when(usersRepository.findByUsername("test")).thenReturn(null);
        when(usersRepository.findByUsername("admin")).thenReturn(null);

        usersService.init();

        verify(usersRepository, times(1)).persist(any(Student.class));
        verify(usersRepository, times(1)).persist(any(Teacher.class));
    }

    @Test
    void testInitializeUser_Failed_WhenUserAlreadyExists() {
        when(usersRepository.findByUsername("test")).thenReturn(new Student());
        when(usersRepository.findByUsername("admin")).thenReturn(new Teacher());
        when(teachingUnitRepository.findByCode("X22720")).thenReturn(new TeachingUnit("X22720", "UE"));

        usersService.init();

        verify(usersRepository, times(1)).persist(any(Student.class));
        verify(usersRepository, never()).persist(any(Teacher.class));
        verify(teachingUnitRepository, times(1)).persist(any(TeachingUnit.class));
    }

    @Test
    void testInitializeUser_Failed_WhenTeachingUnitAlreadyExists() {
        when(usersRepository.findByUsername("test")).thenReturn(null);
        when(usersRepository.findByUsername("admin")).thenReturn(null);
        when(teachingUnitRepository.findByCode("X22720")).thenReturn(new TeachingUnit("X22720", "UE"));

        usersService.init();

        verify(usersRepository, times(1)).persist(any(Student.class));
        verify(usersRepository, times(1)).persist(any(Teacher.class));
        verify(teachingUnitRepository, never()).persist(any(TeachingUnit.class));
    }

    @Test
    void testInitializerUser_Success_WhenTeachingUnitNotFound(){
        when(usersRepository.findByUsername("test")).thenReturn(null);
        when(usersRepository.findByUsername("admin")).thenReturn(null);
        when(teachingUnitRepository.findByCode("X22720")).thenReturn(null);

        usersService.init();

        verify(usersRepository, times(1)).persist(any(Student.class));
        verify(usersRepository, times(1)).persist(any(Teacher.class));
        verify(teachingUnitRepository, times(1)).persist(any(TeachingUnit.class));
    }

}
