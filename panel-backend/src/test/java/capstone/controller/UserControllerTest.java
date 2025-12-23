package capstone.controller;

import capstone.controller.credentials.TeachingUnitCredentials;
import capstone.controller.credentials.UpdateRoleUserDTO;
import capstone.controller.credentials.UserCredentials;
import capstone.core.entity.teachingunit.TeachingUnit;
import capstone.core.entity.user.Student;
import capstone.core.entity.user.Teacher;
import capstone.core.entity.user.UserRole;
import capstone.core.entity.user.Users;
import capstone.core.service.UserRoleService;
import capstone.core.service.UsersService;
import capstone.core.service.exception.RoleNotFoundException;
import capstone.core.service.exception.teachingunit.TeachingUnitNotFoundException;
import capstone.core.service.exception.user.UserNotFoundException;
import capstone.core.service.exception.user.UsernameAlreadyExistsException;
import capstone.core.util.TokenResponse;
import jakarta.ws.rs.core.Response;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;

import java.util.ArrayList;
import java.util.Collection;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;


public class UserControllerTest {

    @Mock
    private UsersService usersService;
    @Mock
    private UserRoleService userRoleService;

    @InjectMocks
    private UserController userController;

    private Users user;
    private UserRole role, role_admin;
    private List<UserRole> roles;
    private Users user1;
    private Users user2;
    private Collection<UserCredentials> usersCredentials;
    private TeachingUnit teachingUnit1;
    private TeachingUnit teachingUnit2;
    UserCredentials userCredentials1;

    @BeforeEach
    public void setUp() {
        MockitoAnnotations.openMocks(this);
        user = new Teacher();
        user.setUsername("testUser");

        role_admin = new UserRole("ADMIN");
        roles = new ArrayList<>();
        UserRole role = new UserRole();
        role.setRole("TEACHER");
        roles.add(role);
        roles.add(role_admin);
        roles.add(new UserRole("STUDENT"));
        user1 = new Student();
        user1.setUsername("Test1");
        user1.setRoles(roles);
        user2 = new Student();
        user2.setUsername("Test2");
        user2.setRoles(roles);

        usersCredentials = new ArrayList<>();
        userCredentials1 = new UserCredentials("user1", "", "", "", "", "", new ArrayList<>());
        usersCredentials.add(userCredentials1);
        usersCredentials.add(new UserCredentials("user2", "", "", "", "", "", new ArrayList<>()));

        teachingUnit1 = new TeachingUnit();
        teachingUnit1.setCode("code1");
        teachingUnit1.setName("TeachingUnit1");

        teachingUnit2 = new TeachingUnit();
        teachingUnit2.setCode("code2");
        teachingUnit2.setName("TeachingUnit2");
    }

    @Test
    void testGetUser_Success_WhenUserFound() {
        when(usersService.findByUsername("testUser")).thenReturn(user);

        Response response = userController.getUser("testUser");

        assertNotNull(response);
        assertEquals(Response.Status.OK.getStatusCode(), response.getStatus());
        assertNotNull(response.getEntity());
        assertInstanceOf(UserCredentials.class, response.getEntity());

        verify(usersService).findByUsername("testUser");
    }

    @Test
    void testGetUser_ThrowException_WhenUserNotFound() {
        when(usersService.findByUsername("nonExistentUser")).thenThrow(new UserNotFoundException("User not found"));

        Response response = userController.getUser("nonExistentUser");

        assertNotNull(response);
        assertEquals(Response.Status.NOT_FOUND.getStatusCode(), response.getStatus());
        assertNull(response.getEntity());

        verify(usersService).findByUsername("nonExistentUser");
    }


    @Test
    void testUpdateRoleUser_WhenUserExists(){

        List<String> roleCome = new ArrayList<>();
        roleCome.add("ADMIN");
        roleCome.add("TEACHER");

        when(usersService.findByUsername("UserUpdate")).thenReturn(user);
        when(userRoleService.findAll()).thenReturn(roles);
        when(userRoleService.findByRole("ADMIN")).thenReturn(role_admin);
        UpdateRoleUserDTO updateRoleUserDTO = new UpdateRoleUserDTO("UserUpdate", roleCome);

        Response response = userController.updateUserRole(updateRoleUserDTO);

        assertNotNull(response);
        assertEquals(Response.Status.OK.getStatusCode(), response.getStatus());

        verify(usersService).findByUsername("UserUpdate");
        verify(userRoleService).findByRole("ADMIN");
        verify(userRoleService,times(2)).findAll();

    }

    @Test
    void testUpdateRoleUser_ThrowException_WhenUserNotExists(){

        List<String> roleCome = new ArrayList<>();
        roleCome.add("ADMIN");
        roleCome.add("TEACHER");

        when(usersService.findByUsername("UserUpdate")).thenThrow(new UserNotFoundException("User not found"));
        UpdateRoleUserDTO updateRoleUserDTO = new UpdateRoleUserDTO("UserUpdate", roleCome);

        Response response = userController.updateUserRole(updateRoleUserDTO);

        assertNotNull(response);
        assertEquals(Response.Status.NOT_FOUND.getStatusCode(), response.getStatus());

        verify(usersService).findByUsername("UserUpdate");

    }

    @Test
    void testUpdateRoleUser_ThrowException_WhenRoleNotExists(){

        List<String> roleCome = new ArrayList<>();
        roleCome.add("ADMIN");
        roleCome.add("TEACHER");

        when(usersService.findByUsername("UserUpdate")).thenReturn(user);
        when(userRoleService.findAll()).thenReturn(roles);
        when(userRoleService.findByRole("TEACHER")).thenThrow(new RoleNotFoundException("Role not found"));
        UpdateRoleUserDTO updateRoleUserDTO = new UpdateRoleUserDTO("UserUpdate", roleCome);

        Response response = userController.updateUserRole(updateRoleUserDTO);

        assertNotNull(response);
        assertEquals(Response.Status.NOT_FOUND.getStatusCode(), response.getStatus());

        verify(usersService).findByUsername("UserUpdate");
        verify(userRoleService).findByRole("ADMIN");
        verify(userRoleService,times(2)).findAll();

    }

    @Test
    void testUpdateToken_Success_WhenUserExists() {
        UserCredentials userCredentials = new UserCredentials();
        userCredentials.setToken("token");
        userCredentials.setUsername("testUser");

        Response response = userController.updateToken(userCredentials);

        assertNotNull(response);
        assertEquals(Response.Status.OK.getStatusCode(), response.getStatus());

        verify(usersService).changeToken("testUser", "token");

    }

    @Test
    void testUpdateToken_ThrowException_WhenUserNotExists() {
        UserCredentials userCredentials = new UserCredentials();
        userCredentials.setToken("token");
        userCredentials.setUsername("noUser");

        doThrow(new UserNotFoundException("User not found")).when(usersService).changeToken("noUser", "token");

        Response response = userController.updateToken(userCredentials);

        assertNotNull(response);
        assertEquals(Response.Status.NOT_FOUND.getStatusCode(), response.getStatus());

        verify(usersService).changeToken("noUser", "token");

    }

    @Test
    void testGetAllUsers_Success(){
        List<Users> users = new ArrayList<>();
        users.add(user1);
        users.add(user2);

        when(usersService.findAll()).thenReturn(users);

        Collection<UserCredentials> results = userController.getUsers();

        assertNotNull(results);
        assertEquals(2, results.size());

        UserCredentials userCred1 = results.stream().filter(u -> u.getUsername().equals("Test1")).findFirst().orElse(null);
        UserCredentials userCred2 = results.stream().filter(u -> u.getUsername().equals("Test2")).findFirst().orElse(null);

        assertNotNull(userCred1);
        assertNotNull(userCred2);
        assertEquals("Test1", userCred1.getUsername());
        assertEquals("Test2", userCred2.getUsername());

        verify(usersService).findAll();
    }

    @Test
    void testGetAllUsers_EmptyList(){
        List<Users> users = new ArrayList<>();

        when(usersService.findAll()).thenReturn(users);

        Collection<UserCredentials> results = userController.getUsers();

        assertNotNull(results);
        assertEquals(0, results.size());

        verify(usersService).findAll();
    }

    @Test
    void testGetAllUsers_NullList(){
        when(usersService.findAll()).thenReturn(null);

        Collection<UserCredentials> results = userController.getUsers();

        assertNull(results);

        verify(usersService).findAll();
    }

    @Test
    void testCreateStudentsWithTeachingUnit_Success_WhenTeachingUnitExist(){

        doNothing().when(usersService).saveStudentsWithTeachingUnit(usersCredentials, "code");

        Response response = userController.createStudentsWithTeachingUnit("code123", usersCredentials);

        assertNotNull(response);
        assertEquals(Response.Status.OK.getStatusCode(), response.getStatus());

        verify(usersService).saveStudentsWithTeachingUnit(usersCredentials, "code123");

    }

    @Test
    void testCreateStudentsWithTeachingUnit_ThrowException_WhenTeachingUnitNotFound(){

        doThrow(new TeachingUnitNotFoundException("Teaching unit not found")).when(usersService).saveStudentsWithTeachingUnit(usersCredentials, "code");

        Response response = userController.createStudentsWithTeachingUnit("code", usersCredentials);

        assertNotNull(response);
        assertEquals(Response.Status.NOT_FOUND.getStatusCode(), response.getStatus());

        verify(usersService).saveStudentsWithTeachingUnit(usersCredentials, "code");

    }


    @Test
    void testGetTeachingUnits_Success_WhenUserFound() {
        Collection<TeachingUnit> teachingUnits = new ArrayList<>();
        teachingUnits.add(teachingUnit1);
        teachingUnits.add(teachingUnit2);

        when(usersService.getTeachingUnits("test")).thenReturn(teachingUnits);

        Collection<TeachingUnitCredentials> result = userController.getTeachingUnits("test");

        assertNotNull(result);
        assertEquals(2, result.size());

        TeachingUnitCredentials tuCred1 = result.stream().filter(tuc -> tuc.getCode().equals("code1")).findFirst().orElse(null);
        TeachingUnitCredentials tuCred2 = result.stream().filter(tuc -> tuc.getCode().equals("code2")).findFirst().orElse(null);

        assertNotNull(tuCred1);
        assertNotNull(tuCred2);
        assertEquals("code1", tuCred1.getCode());
        assertEquals("TeachingUnit1", tuCred1.getName());
        assertEquals("code2", tuCred2.getCode());
        assertEquals("TeachingUnit2", tuCred2.getName());

        verify(usersService).getTeachingUnits("test");
    }

    @Test
    void testGetTeachingUnits_ThrowException_WhenUserNotFound() {
        when(usersService.getTeachingUnits("tien")).thenThrow(new UserNotFoundException("User not found"));

        Collection<TeachingUnitCredentials> result = userController.getTeachingUnits("tien");

        assertNotNull(result);
        assertTrue(result.isEmpty());

        verify(usersService).getTeachingUnits("tien");
    }

    @Test
    void testRemoveUserFromTeachingUnit_Success_WhenNoThrow(){
        doNothing().when(usersService).removeUserFromTeachingUnit("test", "code");

        Response result = userController.removeUserFromTeachingUnit("test", "code");

        assertNotNull(result);
        assertEquals(Response.Status.OK.getStatusCode(), result.getStatus());

        verify(usersService).removeUserFromTeachingUnit("test", "code");
    }

    @Test
    void testRemoveUserFromTeachingUnit_ThrowException_WhenUsernameNotFound(){
        doThrow(new UserNotFoundException("User not found")).when(usersService).removeUserFromTeachingUnit("tien", "code");

        Response result = userController.removeUserFromTeachingUnit("tien", "code");

        assertNotNull(result);
        assertEquals(Response.Status.NOT_FOUND.getStatusCode(), result.getStatus());

        verify(usersService).removeUserFromTeachingUnit("tien", "code");
    }

    @Test
    void testRemoveUserFromTeachingUnit_ThrowException_WhenTeachingUnitNotFound(){
        doThrow(new TeachingUnitNotFoundException("Teaching unit not found")).when(usersService).removeUserFromTeachingUnit("test", "code");

        Response result = userController.removeUserFromTeachingUnit("test", "code");

        assertNotNull(result);
        assertEquals(Response.Status.NOT_FOUND.getStatusCode(), result.getStatus());

        verify(usersService).removeUserFromTeachingUnit("test", "code");
    }

    @Test
    void testSaveStudent_success_WhenStudentNoExist(){

        Response response = userController.registersStudent(userCredentials1);

        assertNotNull(response);
        assertEquals(Response.Status.CREATED.getStatusCode(), response.getStatus());

        verify(usersService).saveStudent(userCredentials1);
    }

    @Test
    void testSaveStudent_ThrowException_WhenSaveFail(){

        when(usersService.saveStudent(userCredentials1)).thenThrow(new UsernameAlreadyExistsException("Username already exists"));

        Response response = userController.registersStudent(userCredentials1);

        assertNotNull(response);
        assertEquals(Response.Status.INTERNAL_SERVER_ERROR.getStatusCode(), response.getStatus());

        verify(usersService).saveStudent(userCredentials1);
    }

    @Test
    void testSaveTeacher_success_WhenTeacherNoExist(){

        Response response = userController.registersTeacher(userCredentials1);

        assertNotNull(response);
        assertEquals(Response.Status.CREATED.getStatusCode(), response.getStatus());

        verify(usersService).saveTeacher(userCredentials1);
    }

    @Test
    void testSaveTeacher_ThrowException_WhenSaveFail(){
        when(usersService.saveTeacher(userCredentials1)).thenThrow(new UsernameAlreadyExistsException("Username already exists"));

        Response response = userController.registersTeacher(userCredentials1);

        assertNotNull(response);
        assertEquals(Response.Status.CONFLICT.getStatusCode(), response.getStatus());

        verify(usersService).saveTeacher(userCredentials1);
    }

    @Test
    void testNewPassword_Success_WhenUserExists() {
        userCredentials1.setPassword("testPassword");
        Response response = userController.newPassword(userCredentials1);

        assertNotNull(response);
        assertEquals(Response.Status.OK.getStatusCode(), response.getStatus());

        verify(usersService).changePassword("user1", "testPassword");

    }

    @Test
    void testNewPassword_ThrowException_WhenUserNotExists() {
        userCredentials1.setPassword("testPassword");
        doThrow(new UserNotFoundException("User not found")).when(usersService).changePassword(userCredentials1.getUsername(), userCredentials1.getPassword());

        Response response = userController.newPassword(userCredentials1);

        assertNotNull(response);
        assertEquals(Response.Status.NOT_FOUND.getStatusCode(), response.getStatus());

        verify(usersService).changePassword("user1", "testPassword");

    }

    @Test
    void testLogin_Success_WhenUserIsStudent() throws Exception {
        userCredentials1.setPassword("password");
        userCredentials1.setUsername("Test1");
        user1.setPassword("password");
        UserRole role_student = new UserRole("STUDENT");
        user1.setRoles(List.of(role_student));
        when(usersService.checkPassword("Test1", "password")).thenReturn(true);
        when(usersService.findByUsername("Test1")).thenReturn(user1);
        when(usersService.generateJwtToken(user1)).thenReturn("generatedToken");

        Response response = userController.login(userCredentials1);

        assertNotNull(response);
        assertEquals(Response.Status.OK.getStatusCode(), response.getStatus());
        TokenResponse tokenResponse = (TokenResponse) response.getEntity();
        assertNotNull(tokenResponse);

        assertEquals("generatedToken", tokenResponse.getJwtToken());
        assertEquals("3600", tokenResponse.getExpiresIn());
        assertEquals(user1.getRoles(), tokenResponse.getRoles());
        assertEquals("STUDENT", user1.getRoles().get(0).getRole());
        assertEquals(user1.getUsername(), tokenResponse.getUsername());

        verify(usersService).checkPassword("Test1", "password");
        verify(usersService).findByUsername("Test1");
        verify(usersService).generateJwtToken(user1);

    }

    @Test
    void testLogin_Success_WhenUserIsTEACHER() throws Exception{
        userCredentials1.setPassword("password");
        userCredentials1.setUsername("Test1");
        UserRole role_teacher = new UserRole("TEACHER");
        user.setRoles(List.of(role_teacher));
        when(usersService.checkPassword("Test1", "password")).thenReturn(true);
        when(usersService.findByUsername("Test1")).thenReturn(user);
        when(usersService.generateJwtToken(user)).thenReturn("generatedToken");

        Response response = userController.login(userCredentials1);

        assertEquals(Response.Status.OK.getStatusCode(), response.getStatus());
        TokenResponse tokenResponse = (TokenResponse) response.getEntity();
        assertNotNull(tokenResponse);

        assertEquals("generatedToken", tokenResponse.getJwtToken());
        assertEquals("3600", tokenResponse.getExpiresIn());
        assertEquals(user.getRoles(), tokenResponse.getRoles());
        assertEquals("TEACHER", user.getRoles().get(0).getRole());
        assertEquals(user.getUsername(), tokenResponse.getUsername());

        verify(usersService).checkPassword("Test1", "password");
        verify(usersService).findByUsername("Test1");
        verify(usersService).generateJwtToken(user);

    }

    @Test
    public void testLogin_Unauthorized_WhenBadPassword() throws Exception {
        userCredentials1.setPassword("wrongPassword");
        userCredentials1.setUsername("testUser");
        when(usersService.checkPassword("testUser", "wrongPassword")).thenReturn(false);

        Response response = userController.login(userCredentials1);

        assertNotNull(response);
        assertEquals(Response.Status.UNAUTHORIZED.getStatusCode(), response.getStatus());

        verify(usersService).checkPassword("testUser", "wrongPassword");
    }


    @Test
    void testLogin_ThrowException_WhenUserNotFound() throws Exception {
        userCredentials1.setPassword("password");
        userCredentials1.setUsername("BadUser");
        //when(usersService.checkPassword("BadUser", "password")).thenThrow(new UserNotFoundException("User not found"));

        doThrow(new UserNotFoundException("User not found")).when(usersService).checkPassword("BadUser", "password");

        Response response = userController.login(userCredentials1);

        assertNotNull(response);
        assertEquals(Response.Status.NOT_FOUND.getStatusCode(), response.getStatus());

        verify(usersService).checkPassword("BadUser", "password");
    }


    @Test
    void testLogin_ThrowException_WhenTokenGenerationWrong() throws Exception {
        userCredentials1.setPassword("password");
        userCredentials1.setUsername("Test1");
        when(usersService.checkPassword("Test1", "password")).thenReturn(true);
        when(usersService.findByUsername("Test1")).thenReturn(user1);
        when(usersService.generateJwtToken(user1)).thenThrow(new RuntimeException("Token generation failed"));

        assertThrows(Exception.class, () -> {
            userController.login(userCredentials1);
        });

        verify(usersService).checkPassword("Test1", "password");
        verify(usersService).findByUsername("Test1");
        verify(usersService).generateJwtToken(user1);
    }


    @Test
    void testAddUserToTeachingUnit_Success_WhenAllGood(){
        doNothing().when(usersService).addUserToTeachingUnit("test", "code");

        Response response = userController.addUserToTeachingUnit("test", "code");

        assertNotNull(response);
        assertEquals(Response.Status.OK.getStatusCode(), response.getStatus());

        verify(usersService).addUserToTeachingUnit("test", "code");
    }

    @Test
    void testAddUserToTeachingUnit_ThrowException_WhenUserNotFound() throws Exception {
        doThrow(new UserNotFoundException("User not found")).when(usersService).addUserToTeachingUnit("BadUser", "code");

        Response response = userController.addUserToTeachingUnit("BadUser", "code");

        assertNotNull(response);
        assertEquals(Response.Status.NOT_FOUND.getStatusCode(), response.getStatus());
        assertEquals("{\"details\":\"User\" }", response.getEntity());

        verify(usersService).addUserToTeachingUnit("BadUser", "code");
    }

    @Test
    void testAddUserToTeachingUnit_TeachingUnitNotFound() {
        doThrow(new TeachingUnitNotFoundException("Teaching unit not found")).when(usersService).addUserToTeachingUnit("test", "BadCode");

        Response response = userController.addUserToTeachingUnit("test", "BadCode");

        assertNotNull(response);
        assertEquals(Response.Status.NOT_FOUND.getStatusCode(), response.getStatus());
        assertEquals("{\"details\":\"TeachingUnit\" }", response.getEntity());

        verify(usersService).addUserToTeachingUnit("test", "BadCode");
    }

}
