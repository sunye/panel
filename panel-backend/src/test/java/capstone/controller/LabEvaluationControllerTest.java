package capstone.controller;

import capstone.controller.credentials.GitProjectCredentials;
import capstone.controller.credentials.LabEvaluationCredentials;
import capstone.core.entity.labevaluation.GitProject;
import capstone.core.entity.labevaluation.LabEvaluation;
import capstone.core.service.LabEvaluationService;
import capstone.core.service.exception.labevaluation.LabEvaluationNotFoundException;
import capstone.core.service.exception.labevaluation.NoGitLabProjectConfiguredException;
import jakarta.ws.rs.core.Response;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;

import java.sql.Date;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.mockito.Mockito.*;

public class LabEvaluationControllerTest {
    @Mock
    private LabEvaluationService labEvaluationService;

    @InjectMocks
    private LabEvaluationController labEvaluationController;

    @BeforeEach
    void setUp() {
        MockitoAnnotations.openMocks(this);
    }

    @Test
    void testRename_ReturnsSuccessResponse_WhenIdIsCorrect() {
        Long id = 1L;
        String newName = "New Name";
        doNothing().when(labEvaluationService).renameLabEvaluation(id, newName);

        Response response = labEvaluationController.rename(id, newName);

        assertNotNull(response);
        assertEquals(Response.Status.OK.getStatusCode(), response.getStatus());
        assertEquals(true, response.getEntity());
        verify(labEvaluationService, times(1)).renameLabEvaluation(id, newName);
    }

    @Test
    void testRename_ReturnsNotFoundResponse_WhenIdIsIncorrect() {
        Long id = 1L;
        String newName = "New Name";
        doThrow(new LabEvaluationNotFoundException(1L)).when(labEvaluationService).renameLabEvaluation(id, newName);

        Response response = labEvaluationController.rename(id, newName);

        assertNotNull(response);
        assertEquals(Response.Status.NOT_FOUND.getStatusCode(), response.getStatus());
        verify(labEvaluationService, times(1)).renameLabEvaluation(id, newName);
    }

    @Test
    void testUpdateStartDate_ReturnsSuccessResponse_WhenIdAndStartDateAreCorrects() {
        Long id = 1L;
        String newStartDate = "2025-01-01";
        doNothing().when(labEvaluationService).updateLabEvaluationStartDate(id, Date.valueOf(newStartDate));

        Response response = labEvaluationController.updateStartDate(id, newStartDate);

        assertNotNull(response);
        assertEquals(Response.Status.OK.getStatusCode(), response.getStatus());
        assertEquals(true, response.getEntity());
        verify(labEvaluationService, times(1)).updateLabEvaluationStartDate(id, Date.valueOf(newStartDate));
    }

    @Test
    void testUpdateStartDate_ReturnsBadRequestResponse_WhenStartDateIsIncorrect() {
        Long id = 1L;
        String newStartDate = "invalid-date";

        Response response = labEvaluationController.updateStartDate(id, newStartDate);

        assertNotNull(response);
        assertEquals(Response.Status.BAD_REQUEST.getStatusCode(), response.getStatus());
        verify(labEvaluationService, times(0)).updateLabEvaluationStartDate(anyLong(), any());
    }

    @Test
    void testUpdateStartDate_ReturnsNotFoundResponse_WhenIdIsIncorrect() {
        Long id = 1L;
        String newStartDate = "2025-01-01";
        doThrow(new LabEvaluationNotFoundException(1L)).when(labEvaluationService).updateLabEvaluationStartDate(id, Date.valueOf(newStartDate));

        Response response = labEvaluationController.updateStartDate(id, newStartDate);

        assertNotNull(response);
        assertEquals(Response.Status.NOT_FOUND.getStatusCode(), response.getStatus());
        verify(labEvaluationService, times(1)).updateLabEvaluationStartDate(id, Date.valueOf(newStartDate));
    }

    @Test
    void testUpdateEndDate_ReturnsSuccessResponse_WhenEndDateAndIdAreCorrects() {
        Long id = 1L;
        String newEndDate = "2025-12-31";

        doNothing().when(labEvaluationService).updateLabEvaluationEndDate(id, Date.valueOf(newEndDate));

        Response response = labEvaluationController.updateEndDate(id, newEndDate);

        assertEquals(Response.Status.OK.getStatusCode(), response.getStatus());
        assertEquals(true, response.getEntity());
        verify(labEvaluationService, times(1)).updateLabEvaluationEndDate(id, Date.valueOf(newEndDate));
    }

    @Test
    void testUpdateEndDate_ReturnsNotFoundResponse_WhenIdIsIncorrect() {
        Long id = 1L;
        String newEndDate = "2025-12-31";

        doThrow(new LabEvaluationNotFoundException(1L)).when(labEvaluationService).updateLabEvaluationEndDate(id, Date.valueOf(newEndDate));

        Response response = labEvaluationController.updateEndDate(id, newEndDate);

        assertEquals(Response.Status.NOT_FOUND.getStatusCode(), response.getStatus());
        verify(labEvaluationService, times(1)).updateLabEvaluationEndDate(id, Date.valueOf(newEndDate));
    }

    @Test
    void testUpdateEndDate_ReturnsBadRequestResponse_WhenEndDateIsIncorrect() {
        Long id = 1L;
        String newEndDate = "invalid-date";

        Response response = labEvaluationController.updateEndDate(id, newEndDate);

        assertEquals(Response.Status.BAD_REQUEST.getStatusCode(), response.getStatus());
        verify(labEvaluationService, never()).updateLabEvaluationEndDate(anyLong(), any());
    }

    @Test
    void testGetGitProject_ReturnsSuccessResponse_WhenIdIsCorrect() {
        Long id = 1L;
        GitProject gitProject = new GitProject();
        gitProject.setGitProjectId(123);
        gitProject.setDescription("Test Project");
        when(labEvaluationService.getGitProject(id)).thenReturn(gitProject);

        Response response = labEvaluationController.getGitProject(id);

        assertNotNull(response);
        assertEquals(Response.Status.OK.getStatusCode(), response.getStatus());
        GitProjectCredentials credentials = (GitProjectCredentials) response.getEntity();
        assertNotNull(credentials);
        assertEquals(123, credentials.getId());
        assertEquals("Test Project", credentials.getDescription());
        verify(labEvaluationService, times(1)).getGitProject(id);
    }

    @Test
    void testGetGitProject_ReturnsNotFoundResponse_WhenNoGitLabProjectIsConfigured() {
        Long id = 1L;
        when(labEvaluationService.getGitProject(id)).thenThrow(new NoGitLabProjectConfiguredException(id));

        Response response = labEvaluationController.getGitProject(id);

        assertNotNull(response);
        assertEquals(Response.Status.NOT_FOUND.getStatusCode(), response.getStatus());
        assertEquals("{\"details\":\"GitProject\" }", response.getEntity());
        verify(labEvaluationService, times(1)).getGitProject(id);
    }

    @Test
    void testGetGitProject_ReturnsNotFoundResponse_WhenLabIdIsIncorrect() {
        Long id = 1L;
        when(labEvaluationService.getGitProject(id)).thenThrow(new LabEvaluationNotFoundException(id));

        Response response = labEvaluationController.getGitProject(id);

        assertNotNull(response);
        assertEquals(Response.Status.NOT_FOUND.getStatusCode(), response.getStatus());
        assertEquals("{\"details\":\"LabEvaluation\" }", response.getEntity());
        verify(labEvaluationService, times(1)).getGitProject(id);
    }

    @Test
    void testAddGitProject_ReturnsSuccessResponse_WhenLabIdIsCorrect() {
        Long id = 1L;
        GitProjectCredentials gitProjectCredentials = new GitProjectCredentials();
        gitProjectCredentials.setId(123);
        gitProjectCredentials.setDescription("Test Git Project");

        doNothing().when(labEvaluationService).addGitProject(id, gitProjectCredentials);

        Response response = labEvaluationController.addGitProject(id, gitProjectCredentials);

        assertEquals(Response.Status.OK.getStatusCode(), response.getStatus());
        assertEquals(true, response.getEntity());
        verify(labEvaluationService, times(1)).addGitProject(id, gitProjectCredentials);
    }

    @Test
    void testAddGitProject_ReturnsNotFoundResponse_WhenLabIdIsIncorrect() {
        Long id = 1L;
        GitProjectCredentials gitProjectCredentials = new GitProjectCredentials();
        gitProjectCredentials.setId(123);
        gitProjectCredentials.setDescription("Test Git Project");

        doThrow(new LabEvaluationNotFoundException(id)).when(labEvaluationService).addGitProject(id, gitProjectCredentials);

        Response response = labEvaluationController.addGitProject(id, gitProjectCredentials);

        assertEquals(Response.Status.NOT_FOUND.getStatusCode(), response.getStatus());
        verify(labEvaluationService, times(1)).addGitProject(id, gitProjectCredentials);
    }

    @Test
    void testUpdateGitProject_ReturnsSuccessResponse_WhenLabIdIsCorrect() {
        Long id = 1L;
        GitProjectCredentials gitProjectCredentials = new GitProjectCredentials();
        gitProjectCredentials.setId(456);
        gitProjectCredentials.setDescription("Updated Git Project");

        doNothing().when(labEvaluationService).updateGitProject(id, gitProjectCredentials);

        Response response = labEvaluationController.updateGitProject(id, gitProjectCredentials);

        assertEquals(Response.Status.OK.getStatusCode(), response.getStatus());
        assertEquals(true, response.getEntity());
        verify(labEvaluationService, times(1)).updateGitProject(id, gitProjectCredentials);
    }

    @Test
    void testUpdateGitProject_ReturnsNotFoundResponse_WhenLabIdIsIncorrect() {
        Long id = 1L;
        GitProjectCredentials gitProjectCredentials = new GitProjectCredentials();
        gitProjectCredentials.setId(456);
        gitProjectCredentials.setDescription("Updated Git Project");

        doThrow(new LabEvaluationNotFoundException(id)).when(labEvaluationService).updateGitProject(id, gitProjectCredentials);

        Response response = labEvaluationController.updateGitProject(id, gitProjectCredentials);

        assertEquals(Response.Status.NOT_FOUND.getStatusCode(), response.getStatus());
        verify(labEvaluationService, times(1)).updateGitProject(id, gitProjectCredentials);
    }

    @Test
    void testGetLabData_ReturnsSuccessResponseWithLabData_WhenLabIdIsCorrect() {
        Long id = 1L;
        LabEvaluation labEvaluation = new LabEvaluation();
        labEvaluation.setId(1L);
        labEvaluation.setName("Lab 1");
        labEvaluation.setStartDate(Date.valueOf("2025-01-01"));
        labEvaluation.setEndDate(Date.valueOf("2025-02-01"));
        when(labEvaluationService.findById(id)).thenReturn(labEvaluation);

        Response response = labEvaluationController.getLabData(id);

        assertNotNull(response);
        assertEquals(Response.Status.OK.getStatusCode(), response.getStatus());
        LabEvaluationCredentials credentials = (LabEvaluationCredentials) response.getEntity();
        assertNotNull(credentials);
        assertEquals(1L, credentials.getId());
        assertEquals("Lab 1", credentials.getName());
        assertEquals(Date.valueOf("2025-01-01"), credentials.getStartDate());
        assertEquals(Date.valueOf("2025-02-01"), credentials.getEndDate());
        verify(labEvaluationService, times(1)).findById(id);
    }

    @Test
    void testGetLabData_ReturnsNotFoundResponse_WhenLabIdIsIncorrect() {
        // Arrange
        Long id = 1L;

        doThrow(new LabEvaluationNotFoundException(id))
                .when(labEvaluationService).findById(id);

        // Act
        Response response = labEvaluationController.getLabData(id);

        // Assert
        assertEquals(Response.Status.NOT_FOUND.getStatusCode(), response.getStatus());
        verify(labEvaluationService, times(1)).findById(id);
    }
}
