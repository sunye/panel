package capstone.core.service.impl;

import capstone.controller.credentials.UserCredentials;
import capstone.core.entity.user.Teacher;
import capstone.core.entity.user.UserRole;
import capstone.core.entity.user.Users;
import capstone.core.service.UserRoleService;
import capstone.core.service.exception.user.UserNotFoundException;
import capstone.core.service.exception.user.UsernameAlreadyExistsException;
import capstone.core.service.impl.UsersServiceImpl;
import capstone.core.util.Constant;
import capstone.data.repository.TeachingUnitRepository;
import capstone.data.repository.UsersRepository;
import io.quarkus.test.junit.QuarkusTest;
import jakarta.inject.Inject;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;

import java.util.ArrayList;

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
        userCredentials = new UserCredentials("Teacher", "test", "test", Constant.getSHA512SecurePassword("password"), "token", "", new ArrayList<>());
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
/*
    @Test
    public void testSaveTeacher_ReturnGood_WhenTeacherNotFound() throws UsernameAlreadyExistsException {
        //when(usersRepository.existsByUsername("testTeacher")).thenReturn(false);
        when(userRoleService.findByRole(UserRoleServiceImpl.TEACHER_ROLE)).thenReturn(teacherRole);
        when(userRoleService.findByRole(UserRoleServiceImpl.ADMIN_ROLE)).thenReturn(adminRole);
        when(usersRepository.save(any(Teacher.class))).thenReturn(new Teacher("Teacher", "test", "test", Constant.getSHA512SecurePassword("password"), "token"));

        Users savedUser = usersService.saveTeacher(userCredentials);

        assertNotNull(savedUser);
        assertEquals("Teacher", savedUser.getUsername());
        assertEquals(Constant.getSHA512SecurePassword("password"), savedUser.getPassword());
        assertEquals("test", savedUser.getFirstname());
        assertEquals("test", savedUser.getLastname());
        //assertEquals("token", savedUser.getJwtToken());
        assertEquals(2, savedUser.getRoles().size());
        assertTrue(savedUser.getRoles().contains(teacherRole));
        assertTrue(savedUser.getRoles().contains(adminRole));

        verify(userRoleService).findByRole(UserRoleServiceImpl.TEACHER_ROLE);
        verify(userRoleService).findByRole(UserRoleServiceImpl.ADMIN_ROLE);
        verify(usersRepository).save(any(Teacher.class));
    }
*/
}
