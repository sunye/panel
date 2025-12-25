package capstone.core.service.impl;

import capstone.core.entity.user.UserRole;
import capstone.core.service.exception.RoleNotFoundException;
import capstone.core.service.impl.UserRoleServiceImpl;
import capstone.data.repository.UserRoleRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;

import java.util.Arrays;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

public class UserRoleServiceImplTest {

    @Mock
    private UserRoleRepository userRoleRepository;

    @InjectMocks
    private UserRoleServiceImpl userRoleService;

    @BeforeEach
    void setUp() {
        MockitoAnnotations.openMocks(this);
    }

    @Test
    void testFindAll_ReturnsAllRoles() {
        List<UserRole> roles = Arrays.asList(
                new UserRole("ADMIN"),
                new UserRole("TEACHER"),
                new UserRole("STUDENT")
        );
        when(userRoleRepository.listAll()).thenReturn(roles);

        List<UserRole> result = userRoleService.findAll();

        assertNotNull(result);
        assertEquals(3, result.size());
        assertTrue(result.contains(new UserRole("ADMIN")));
        assertTrue(result.contains(new UserRole("TEACHER")));
        assertTrue(result.contains(new UserRole("STUDENT")));
        verify(userRoleRepository, times(1)).listAll();
    }

    @Test
    void testFindByRole_ReturnsRole_WhenRoleExists() {
        UserRole role = new UserRole("ADMIN");
        when(userRoleRepository.findByRole("ADMIN")).thenReturn(role);

        UserRole result = userRoleService.findByRole("ADMIN");

        assertNotNull(result);
        assertEquals("ADMIN", result.getRole());
    }

    @Test
    void testFindByRole_ThrowsException_WhenRoleDoesNotExist() {
        when(userRoleRepository.findByRole("UNKNOWN")).thenReturn(null);

        assertThrows(RoleNotFoundException.class, () -> userRoleService.findByRole("UNKNOWN"));
        verify(userRoleRepository, times(1)).findByRole("UNKNOWN");
    }

    @Test
    void testSaveRole_DoesNotThrow_WhenRoleDoesNotExist() {
        // Arrange
        UserRole role = new UserRole("NEW_ROLE");
        when(userRoleRepository.findByRole("NEW_ROLE")).thenReturn(null);

        assertDoesNotThrow(() -> userRoleService.saveRole(role));

        verify(userRoleRepository, times(1)).persist(role);
    }

    @Test
    void testSaveRole_DoNotSaveRole_WhenRoleAlreadyExists() {
        UserRole role = new UserRole("EXISTING_ROLE");
        when(userRoleRepository.findByRole("EXISTING_ROLE")).thenReturn(role);

        userRoleService.saveRole(role);

        verify(userRoleRepository, never()).persist(role);
    }
}
