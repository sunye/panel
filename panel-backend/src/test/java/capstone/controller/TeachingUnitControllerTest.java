package capstone.controller;

import capstone.controller.credentials.LabEvaluationCredentials;
import capstone.controller.credentials.TeachingUnitCredentials;
import capstone.controller.credentials.UserCredentials;
import capstone.core.entity.labevaluation.LabEvaluation;
import capstone.core.entity.teachingunit.TeachingUnit;
import capstone.core.entity.user.Student;
import capstone.core.entity.user.Teacher;
import capstone.core.entity.user.Users;
import capstone.core.service.TeachingUnitService;

import capstone.core.service.exception.teachingunit.TeachingUnitAlreadyExistsException;
import capstone.core.service.exception.teachingunit.TeachingUnitNotFoundException;
import jakarta.ws.rs.core.Response;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;

import java.sql.Date;
import java.util.Arrays;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.Mockito.*;

public class TeachingUnitControllerTest {
    @Mock
    private TeachingUnitService teachingUnitService;

    @InjectMocks
    private TeachingUnitController teachingUnitController;

    @BeforeEach
    void setUp() {
        MockitoAnnotations.openMocks(this);
    }

    @Test
    void testGetTeachingUnits_ReturnsSuccessResponseWithAllTeachingUnit() {
        List<TeachingUnit> mockTeachingUnits = List.of(
                new TeachingUnit("XU1", "Teaching Unit 1"),
                new TeachingUnit("XU2", "Teaching Unit 2")
        );

        when(teachingUnitService.findAll()).thenReturn(mockTeachingUnits);

        Response response = teachingUnitController.getTeachingUnits();
        assertEquals(Response.Status.OK.getStatusCode(), response.getStatus());

        List<TeachingUnitCredentials> result = (List<TeachingUnitCredentials>) response.getEntity();
        assertEquals(2, result.size());
        assertEquals(result.get(0).getCode(),"XU1");
        assertEquals(result.get(0).getName(),"Teaching Unit 1");
        assertEquals(result.get(1).getCode(),"XU2");
        assertEquals(result.get(1).getName(),"Teaching Unit 2");

        verify(teachingUnitService, times(1)).findAll();
    }

    @Test
    void testGetTeachingUnit_ReturnsSuccessResponse_WhenCodeIsCorrect() {
        TeachingUnit mockTeachingUnit = new TeachingUnit("XU1", "Teaching Unit 1");
        when(teachingUnitService.findByCode("XU1")).thenReturn(mockTeachingUnit);

        Response response = teachingUnitController.getTeachingUnit("XU1");
        assertEquals(Response.Status.OK.getStatusCode(), response.getStatus());

        TeachingUnitCredentials result = (TeachingUnitCredentials) response.getEntity();
        assertEquals("XU1", result.getCode());
        assertEquals("Teaching Unit 1", result.getName());
        verify(teachingUnitService, times(1)).findByCode("XU1");
    }

    @Test
    void testGetTeachingUnit_ReturnsNotFoundResponse_WhenCodeIsIncorrect() {
        when(teachingUnitService.findByCode("XU1")).thenThrow(new TeachingUnitNotFoundException("XU1"));

        Response response = teachingUnitController.getTeachingUnit("XU1");
        assertEquals(Response.Status.NOT_FOUND.getStatusCode(), response.getStatus());
        verify(teachingUnitService, times(1)).findByCode("XU1");
    }

    @Test
    void testCreateTeachingUnit_ReturnsSuccessResponse_WhenTeachingUnitDoesNotExists() {
        TeachingUnitCredentials credentials = new TeachingUnitCredentials("XU1", "Teaching Unit 1");

        Response response = teachingUnitController.createTeachingUnit(credentials);
        assertEquals(Response.Status.OK.getStatusCode(), response.getStatus());
        verify(teachingUnitService, times(1)).saveTeachingUnit(credentials);
    }

    @Test
    void testCreateTeachingUnit_ReturnsConflictResponse_WhenTeachingUnitAlreadyExists() {
        TeachingUnitCredentials credentials = new TeachingUnitCredentials("XU1", "Teaching Unit 1");
        doThrow(new TeachingUnitAlreadyExistsException("XU1"))
                .when(teachingUnitService).saveTeachingUnit(credentials);

        Response response = teachingUnitController.createTeachingUnit(credentials);
        assertEquals(Response.Status.CONFLICT.getStatusCode(), response.getStatus());
        verify(teachingUnitService, times(1)).saveTeachingUnit(credentials);
    }

    @Test
    void testGetUsers_ReturnsSuccessResponseWithAllTeachingUnitUsers_WhenCodeIsCorrect() {
        Users student = new Student("E200990S", "Rayane", "Tabti", "my-password", "E200990S");
        Users teacher = new Teacher("teacher01", "Bob", "Martin", "his-password", "gplat-tok");

        List<Users> mockUsers = List.of(student, teacher);

        when(teachingUnitService.getUsers("XU1")).thenReturn(mockUsers);

        Response response = teachingUnitController.getUsers("XU1");
        assertEquals(Response.Status.OK.getStatusCode(), response.getStatus());

        List<UserCredentials> result = (List<UserCredentials>) response.getEntity();
        assertEquals(2, result.size());

        UserCredentials studentCred = result.get(0);
        UserCredentials teacherCred = result.get(1);

        assertEquals(studentCred.getUsername(), student.getUsername());
        assertEquals(studentCred.getNumber(), "E200990S");

        assertEquals(teacherCred.getUsername(), teacher.getUsername());
        assertEquals(teacherCred.getNumber(),null);
        assertEquals(teacherCred.getToken(), "gplat-tok");

        assertEquals(studentCred.getPassword(),null);
        assertEquals(teacherCred.getPassword(),null);

        verify(teachingUnitService, times(1)).getUsers("XU1");
    }

    @Test
    void testGetUsers_returnsNotFoundResponse_WhenCodeIsIncorrect() {
        when(teachingUnitService.getUsers("XU1")).thenThrow(new TeachingUnitNotFoundException("XU1"));

        Response response = teachingUnitController.getUsers("XU1");
        assertEquals(Response.Status.NOT_FOUND.getStatusCode(), response.getStatus());
        verify(teachingUnitService, times(1)).getUsers("XU1");
    }

    @Test
    void testRenameTeachingUnit_ReturnsSuccessResponse_WhenCodeIsCorrect() {
        Response response = teachingUnitController.rename("XU1", "New Name");
        assertEquals(Response.Status.OK.getStatusCode(), response.getStatus());
        verify(teachingUnitService, times(1)).renameTeachingUnit("XU1", "New Name");
    }

    @Test
    void testRenameTeachingUnit_ReturnsNotFoundResponse() {
        doThrow(new TeachingUnitNotFoundException("XU1"))
                .when(teachingUnitService).renameTeachingUnit("XU1", "New Name");

        Response response = teachingUnitController.rename("XU1", "New Name");
        assertEquals(Response.Status.NOT_FOUND.getStatusCode(), response.getStatus());
        verify(teachingUnitService, times(1)).renameTeachingUnit("XU1", "New Name");
    }

    @Test
    void testGetAllLabEvaluations_ReturnsSuccessResponse_WhenCodeIsCorrect() {
        String code = "XU1";

        LabEvaluation labEvaluation1 = new LabEvaluation();
        labEvaluation1.setId(1L);
        labEvaluation1.setName("Evaluation 1");
        labEvaluation1.setStartDate(new Date(2025, 1, 1));
        labEvaluation1.setEndDate(new Date(2025, 1, 15));

        LabEvaluation labEvaluation2 = new LabEvaluation();
        labEvaluation2.setId(2L);
        labEvaluation2.setName("Evaluation 2");
        labEvaluation2.setStartDate(new Date(2025, 2, 1));
        labEvaluation2.setEndDate(new Date(2025, 2, 15));

        when(teachingUnitService.findAllLabEvaluations(code)).thenReturn(Arrays.asList(labEvaluation1, labEvaluation2));

        Response response = teachingUnitController.getAllLabEvaluations(code);

        assertEquals(Response.Status.OK.getStatusCode(), response.getStatus());

        List<LabEvaluationCredentials> credentials = (List<LabEvaluationCredentials>) response.getEntity();
        assertEquals(2, credentials.size());
        assertEquals(1L, credentials.get(0).getId());
        assertEquals(2L, credentials.get(1).getId());

        verify(teachingUnitService, times(1)).findAllLabEvaluations(code);
    }

    @Test
    void testGetAllLabEvaluations_ReturnsNotFoundResponse_WhenCodeIsIncorrect() {
        String code = "XU1";

        when(teachingUnitService.findAllLabEvaluations(code)).thenThrow(new TeachingUnitNotFoundException("XU1"));

        Response response = teachingUnitController.getAllLabEvaluations(code);

        assertEquals(Response.Status.NOT_FOUND.getStatusCode(), response.getStatus());
        verify(teachingUnitService, times(1)).findAllLabEvaluations(code);
    }

    @Test
    void testAddEvaluationToTeachingUnit_ReturnsSuccessResponse_WhenCodeIsCorrect() {
        String code = "XU1";
        LabEvaluationCredentials credentials = new LabEvaluationCredentials();
        credentials.setId(1L);
        credentials.setName("Evaluation 1");
        credentials.setStartDate(new Date(2024, 1, 1));
        credentials.setEndDate(new Date(2024, 1, 15));

        doNothing().when(teachingUnitService).addLabEvaluation(code, credentials);

        Response response = teachingUnitController.addEvaluationToTeachingUnit(code, credentials);

        assertEquals(Response.Status.OK.getStatusCode(), response.getStatus());
        verify(teachingUnitService, times(1)).addLabEvaluation(code, credentials);
    }

    @Test
    void testAddEvaluationToTeachingUnit_ReturnsNotFoundResponse_WhenCodeIsIncorrect() {
        String code = "XU1";
        LabEvaluationCredentials credentials = new LabEvaluationCredentials();
        credentials.setId(1L);
        credentials.setName("Evaluation 1");
        credentials.setStartDate(new Date(2024, 1, 1));
        credentials.setEndDate(new Date(2024, 1, 15));

        doThrow(new TeachingUnitNotFoundException("XU1"))
                .when(teachingUnitService).addLabEvaluation(code, credentials);

        Response response = teachingUnitController.addEvaluationToTeachingUnit(code, credentials);

        assertEquals(Response.Status.NOT_FOUND.getStatusCode(), response.getStatus());
        verify(teachingUnitService, times(1)).addLabEvaluation(code, credentials);
    }

    @Test
    void testGetTeacherWithToken_ReturnsSuccessResponse_WhenCodeIsCorrect() {
        String code = "XU1";
        Teacher teacher = new Teacher("teacher01", "Bob", "Martin", "his-password", "gplat-tok");
        when(teachingUnitService.getUsers(code)).thenReturn(List.of(teacher));

        Response response = teachingUnitController.getTeacherWithToken(code);

        assertEquals(Response.Status.OK.getStatusCode(), response.getStatus());
        UserCredentials credentials = (UserCredentials) response.getEntity();
        assertEquals("teacher01", credentials.getUsername());
        assertEquals("Bob", credentials.getFirstname());
        assertEquals("Martin", credentials.getLastname());
        assertEquals("gplat-tok", credentials.getToken());
    }

    @Test
    void testGetTeacherWithToken_ReturnsNotFoundResponse_WhenCodeIsIncorrect() {
        String code = "XU1";
        when(teachingUnitService.getUsers(code)).thenThrow(new TeachingUnitNotFoundException(code));

        Response response = teachingUnitController.getTeacherWithToken(code);

        assertEquals(Response.Status.NOT_FOUND.getStatusCode(), response.getStatus());
        assertEquals("{\"details\":\"TeachingUnit\" }", response.getEntity());
    }

    @Test
    void testGetTeacherWithToken_ReturnsNotFoundResponse_WhenNoTeacherAssociated() {
        String code = "XU1";
        Users student = new Student("E200990S", "Rayane", "Tabti", "password", "E200990S");
        when(teachingUnitService.getUsers(code)).thenReturn(List.of(student));

        Response response = teachingUnitController.getTeacherWithToken(code);

        // Assert
        assertEquals(Response.Status.NOT_FOUND.getStatusCode(), response.getStatus());
        assertEquals("{\"details\":\"Teacher\" }", response.getEntity());
    }
}