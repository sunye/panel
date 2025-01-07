package capstone.core.service.impl;

import capstone.controller.credentials.UserCredentials;
import capstone.core.entity.user.Student;
import capstone.core.entity.user.Teacher;
import capstone.core.entity.user.UserRole;
import capstone.core.entity.user.Users;
import capstone.core.service.UserRoleService;
import capstone.core.service.exception.user.UserNotFoundException;
import capstone.core.service.exception.user.UsernameAlreadyExistsException;
import capstone.core.util.Constant;
import capstone.data.repository.TeachingUnitRepository;
import capstone.data.repository.UsersRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;

import java.util.ArrayList;
import java.util.List;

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

    @BeforeEach
    void setUp() {
        MockitoAnnotations.openMocks(this);
        userCredentials = new UserCredentials("Teacher", "test", "test","password", "token", "", new ArrayList<>());
        teacherRole = new UserRole(UserRoleServiceImpl.TEACHER_ROLE);
        adminRole = new UserRole(UserRoleServiceImpl.ADMIN_ROLE);
        studentRole = new UserRole(UserRoleServiceImpl.STUDENT_ROLE);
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

        when(usersRepository.findByUsername(username)).thenThrow(new UserNotFoundException("User not found"));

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

        when(usersRepository.save(any(Teacher.class))).thenAnswer(invocation -> invocation.getArgument(0));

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
        verify(usersRepository).save(any(Teacher.class));
    }


    @Test
    void testSaveTeacher_ThrowException_WhenTeacherAlreadyExists() {

        when(usersRepository.findByUsername("Teacher")).thenReturn(new Teacher("Teacher", "test", "test", Constant.getSHA512SecurePassword("password"), "token"));

        assertThrows(UsernameAlreadyExistsException.class, () -> {
            usersService.saveTeacher(userCredentials);
        });

        verify(usersRepository).findByUsername("Teacher");
        verify(userRoleService, never()).findByRole(anyString());
        verify(usersRepository, never()).save(any(Teacher.class));
    }

    @Test
    void testSaveStudent_ReturnGood_WhenStudentNotFound(){
        userCredentials.setUsername("Student");
        userCredentials.setToken("");
        userCredentials.setNumber("123456");
        when(usersRepository.findByUsername("Student")).thenReturn(null);
        when(userRoleService.findByRole(UserRoleServiceImpl.STUDENT_ROLE)).thenReturn(studentRole);

        when(usersRepository.save(any(Student.class))).thenAnswer(invocation -> invocation.getArgument(0));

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
        verify(usersRepository).save(any(Student.class));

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
        verify(usersRepository, never()).save(any(Student.class));
    }

    @Test
    void testFindAll_ReturnListOfUsers_WhenUsersExist(){
        Users user1 = new Teacher("Teacher", "test", "test", Constant.getSHA512SecurePassword("password"), "token");
        Users user2 = new Student("Student", "test", "test", Constant.getSHA512SecurePassword("password"), "123456");
        List<Users> usersList = List.of(user1, user2);
        when(usersRepository.findAll()).thenReturn(usersList);

        List<Users> users = usersService.findAll();

        assertNotNull(users);
        assertEquals(2, users.size());
        assertTrue(users.contains(user1));
        assertTrue(users.contains(user2));
        assertFalse(users.contains(new Teacher("TeacherFalse", "test", "test", Constant.getSHA512SecurePassword("password"), "token")));

        verify(usersRepository).findAll();
    }

}
