package capstone.core.service.impl;

import capstone.controller.credentials.GitProjectCredentials;
import capstone.core.entity.labevaluation.GitProject;
import capstone.core.entity.labevaluation.LabEvaluation;
import capstone.core.service.exception.labevaluation.LabEvaluationNotFoundException;
import capstone.core.service.exception.labevaluation.NoGitLabProjectConfiguredException;
import capstone.data.repository.GitProjectRepository;
import capstone.data.repository.LabEvaluationRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;

import java.sql.Date;
import java.util.*;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;
class LabEvaluationServiceImplTest {
    @Mock
    LabEvaluationRepository labEvaluationRepository;

    @Mock
    GitProjectRepository gitProjectRepository;

    @InjectMocks
    LabEvaluationServiceImpl labEvaluationService;

    private LabEvaluation labEvaluation;

    @BeforeEach
    void setUp() {
        MockitoAnnotations.openMocks(this);
        labEvaluation = new LabEvaluation();
    }

    @Test
    void testFindById_DoesNotThrow_WhenLabEvaExist() {
        when(labEvaluationRepository.findById(any())).thenReturn((labEvaluation));

        LabEvaluation result = labEvaluationService.findById(1L);
        // Two times because it calls the exists(id) and that function call findById()
        verify(labEvaluationRepository, times(2)).findById(any());
        assertEquals(result, labEvaluation);
    }

    @Test
    void testFindById_ThrowException_WhenLabEvaDoesNotExist() {
        when(labEvaluationRepository.findById(any())).thenReturn(null);

        assertThrows(LabEvaluationNotFoundException.class, () -> labEvaluationService.findById(1L));
        verify(labEvaluationRepository, times(1)).findById(any());
    }

    @Test
    void testRenameLabEva_DoesNotThrow_WhenLabEvaDoesNotExist() {
        labEvaluation.setName("lab");
        when(labEvaluationRepository.findById(any())).thenReturn((labEvaluation));

        assertDoesNotThrow(() -> labEvaluationService.renameLabEvaluation(1L, "labNewName"));

        // Two times because it calls the exists(id) and that function call findById()
        verify(labEvaluationRepository, times(2)).findById(any());
        verify(labEvaluationRepository, times(1)).persist(any(LabEvaluation.class));
        assertEquals("labNewName", labEvaluation.getName());
        assertNotEquals("lab", labEvaluation.getName());
    }

    @Test
    void testRenameLabEva_ThrowException_WhenLabEvaNotExist() {
        labEvaluation.setName("lab");
        when(labEvaluationRepository.findById(any())).thenReturn(null);

        assertThrows(LabEvaluationNotFoundException.class, () -> labEvaluationService.renameLabEvaluation(1L, "labNewName"));

        verify(labEvaluationRepository, times(1)).findById(any());
        verify(labEvaluationRepository, times(0)).persist(any(LabEvaluation.class));
        assertNotEquals("labNewName", labEvaluation.getName());
        assertEquals("lab", labEvaluation.getName());
    }

    @Test
    void testUpdateStartDate_DoesNotThrow_WhenLabEvaExist() {
        labEvaluation.setStartDate(new Date(1, 1, 1));
        labEvaluation.setEndDate(new Date(1, 1, 3));

        when(labEvaluationRepository.findById(any())).thenReturn((labEvaluation));

        assertDoesNotThrow(() -> labEvaluationService.updateLabEvaluationStartDate(1L, new Date(1, 1, 2)));

        verify(labEvaluationRepository, times(2)).findById(any());
        verify(labEvaluationRepository, times(1)).persist(any(LabEvaluation.class));
        assertEquals(new Date(1, 1, 2), labEvaluation.getStartDate());
    }

    @Test
    void testUpdateEndDate_ThrowException_WhenLabEvaDoesNotExist() {
        when(labEvaluationRepository.findById(any())).thenReturn(null);

        assertThrows(LabEvaluationNotFoundException.class, () -> labEvaluationService.updateLabEvaluationStartDate(1L, new Date(1, 1, 2)));

        verify(labEvaluationRepository, times(1)).findById(any());
        verify(labEvaluationRepository, times(0)).persist(any(LabEvaluation.class));
        assertNotEquals(new Date(1, 1, 2), labEvaluation.getStartDate());
    }

    @Test
    void testUpdateEndDate_ThrowException_WhenStartDateIfAfterEndDate() {
        labEvaluation.setStartDate(new Date(1, 1, 1));
        labEvaluation.setEndDate(new Date(1, 1, 2));

        when(labEvaluationRepository.findById(any())).thenReturn((labEvaluation));

        assertThrows(IllegalArgumentException.class, () -> labEvaluationService.updateLabEvaluationStartDate(1L, new Date(1, 1, 3)));

        verify(labEvaluationRepository, times(2)).findById(any());
        verify(labEvaluationRepository, times(0)).persist(any(LabEvaluation.class));
        assertNotEquals(new Date(1, 1, 3), labEvaluation.getStartDate());
    }

    @Test
    void testUpdateEndDate_DoesNotThrow_WhenLabEvaExist() {
        labEvaluation.setStartDate(new Date(1, 1, 1));
        labEvaluation.setEndDate(new Date(1, 1, 2));

        when(labEvaluationRepository.findById(any())).thenReturn((labEvaluation));

        assertDoesNotThrow(() -> labEvaluationService.updateLabEvaluationEndDate(1L, new Date(1, 1, 3)));

        verify(labEvaluationRepository, times(2)).findById(any());
        verify(labEvaluationRepository, times(1)).persist(any(LabEvaluation.class));
        assertEquals(new Date(1, 1, 3), labEvaluation.getEndDate());
    }

    @Test
    void testUpdateStartDate_ThrowException_WhenLabEvaDoesNotExist() {
        when(labEvaluationRepository.findById(any())).thenReturn(null);

        assertThrows(LabEvaluationNotFoundException.class, () -> labEvaluationService.updateLabEvaluationEndDate(1L, new Date(1, 1, 2)));

        verify(labEvaluationRepository, times(1)).findById(any());
        verify(labEvaluationRepository, times(0)).persist(any(LabEvaluation.class));
        assertNotEquals(new Date(1, 1, 2), labEvaluation.getEndDate());
    }

    @Test
    void testUpdateStartDate_ThrowException_WhenStartDateIfAfterEndDate() {
        labEvaluation.setStartDate(new Date(1, 1, 2));
        labEvaluation.setEndDate(new Date(1, 1, 3));

        when(labEvaluationRepository.findById(any())).thenReturn((labEvaluation));

        assertThrows(IllegalArgumentException.class, () -> labEvaluationService.updateLabEvaluationEndDate(1L, new Date(1, 1, 1)));

        verify(labEvaluationRepository, times(2)).findById(any());
        verify(labEvaluationRepository, times(0)).persist(any(LabEvaluation.class));
        assertNotEquals(new Date(1, 1, 1), labEvaluation.getEndDate());
    }

    @Test
    void testGetGitProject_DoesNotThrow_WhenGitProjectExist(){
        GitProject gitProject = new GitProject();
        labEvaluation.setReferenceProject(gitProject);

        when(labEvaluationRepository.findById(any())).thenReturn((labEvaluation));

        GitProject result = labEvaluationService.getGitProject(1L);
        // Two times because it calls the exists(id) and that function call findById()
        verify(labEvaluationRepository, times(2)).findById(any());
        assertEquals(result, labEvaluation.getReferenceProject());
    }

    @Test
    void testGetGitProject_ThrowException_WhenLabEvaDoesNotExist(){
        when(labEvaluationRepository.findById(any())).thenReturn(null);

        assertThrows(LabEvaluationNotFoundException.class, () -> labEvaluationService.getGitProject(1L));
        verify(labEvaluationRepository, times(1)).findById(any());
    }

    @Test
    void testGetGitProject_ThrowException_WhenGitProjectDoesNotExist(){
        when(labEvaluationRepository.findById(any())).thenReturn((labEvaluation));

        assertThrows(NoGitLabProjectConfiguredException.class, () -> labEvaluationService.getGitProject(1L));
        // Two times because it calls the exists(id) and that function call findById()
        verify(labEvaluationRepository, times(2)).findById(any());
    }

    @Test
    void testUpdateGitProject_DoesNotThrow_WhenGitProjectExist(){
        GitProject gitProject = new GitProject();
        labEvaluation.setReferenceProject(gitProject);
        GitProjectCredentials gitProjectCredentials = new GitProjectCredentials(21646, "description");

        when(labEvaluationRepository.findById(any())).thenReturn((labEvaluation));

        labEvaluationService.updateGitProject(1L, gitProjectCredentials);
        // Two times because it calls the exists(id) and that function call findById()
        verify(labEvaluationRepository, times(2)).findById(any());
        verify(labEvaluationRepository, times(1)).persist(any(LabEvaluation.class));
        verify(gitProjectRepository, times(1)).persist(any(GitProject.class));

        assertEquals(21646, labEvaluation.getReferenceProject().getGitProjectId());
        assertEquals("description", labEvaluation.getReferenceProject().getDescription());
    }

    @Test
    void testUpdateGitProject_ThrowException_WhenLabEvaDoesNotExist(){
        GitProjectCredentials gitProjectCredentials = new GitProjectCredentials(21646, "description");
        when(labEvaluationRepository.findById(any())).thenReturn(null);

        assertThrows(LabEvaluationNotFoundException.class, () -> labEvaluationService.updateGitProject(1L, gitProjectCredentials));
        verify(labEvaluationRepository, times(1)).findById(any());
    }

    @Test
    void testAddGitProject_DoesNotThrow_WhenGitProjectExist(){
        GitProjectCredentials gitProjectCredentials = new GitProjectCredentials(21646, "description");

        when(labEvaluationRepository.findById(any())).thenReturn((labEvaluation));

        labEvaluationService.addGitProject(1L, gitProjectCredentials);
        // Two times because it calls the exists(id) and that function call findById()
        verify(labEvaluationRepository, times(2)).findById(any());
        verify(labEvaluationRepository, times(1)).persist(any(LabEvaluation.class));
        verify(gitProjectRepository, times(1)).persist(any(GitProject.class));

        assertEquals(21646, labEvaluation.getReferenceProject().getGitProjectId());
        assertEquals("description", labEvaluation.getReferenceProject().getDescription());
    }

    @Test
    void testAddGitProject_ThrowException_WhenLabEvaDoesNotExist(){
        GitProjectCredentials gitProjectCredentials = new GitProjectCredentials(21646, "description");
        when(labEvaluationRepository.findById(any())).thenReturn(null);

        assertThrows(LabEvaluationNotFoundException.class, () -> labEvaluationService.addGitProject(1L, gitProjectCredentials));
        verify(labEvaluationRepository, times(1)).findById(any());
    }
}
