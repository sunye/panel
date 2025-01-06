package capstone.core.service.impl;

import capstone.core.entity.user.Teacher;
import capstone.core.entity.user.Users;
import capstone.core.service.UserRoleService;
import capstone.core.service.exception.user.UserNotFoundException;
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

    @BeforeEach
    void setUp() {
        MockitoAnnotations.openMocks(this);
    }
/*
    @Test
    void checkPassword_ReturnsTrue_WhenValidPassword() {
        String username = "testUser";
        String password = "password";
        String hashedPassword = Constant.getSHA512SecurePassword("password");
        Users user = new Teacher(username, "Test", "User", hashedPassword, "token");
        when(usersRepository.findByUsername(username)).thenReturn(user);

        Boolean result = usersService.checkPassword(username, password);

        assertTrue(result);

        verify(usersRepository, times(1)).findByUsername(username);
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

        verify(usersRepository, times(1)).findByUsername(username);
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

*/

}
