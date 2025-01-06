package capstone.core;

import capstone.core.entity.user.Teacher;
import capstone.core.entity.user.Users;
import capstone.core.service.UserRoleService;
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

import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.when;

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

    @Test
    void checkPassword_ReturnsTrue_WhenValidPassword() {
        String username = "testUser";
        String password = "password";
        String hashedPassword = Constant.getSHA512SecurePassword("password");
        Users user = new Teacher(username, "Test", "User", hashedPassword, "token");
        when(usersRepository.findByUsername(username)).thenReturn(user);

        Boolean result = usersService.checkPassword(username, password);

        assertTrue(result);
    }





}
