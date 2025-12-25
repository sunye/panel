package capstone.core.service.impl;

import capstone.controller.credentials.LabEvaluationCredentials;
import capstone.controller.credentials.TeachingUnitCredentials;
import capstone.core.entity.labevaluation.LabEvaluation;
import capstone.core.entity.teachingunit.TeachingUnit;
import capstone.core.entity.user.Users;
import capstone.core.service.exception.teachingunit.TeachingUnitAlreadyExistsException;
import capstone.core.service.exception.teachingunit.TeachingUnitNotFoundException;
import capstone.core.service.impl.TeachingUnitServiceImpl;
import capstone.data.repository.LabEvaluationRepository;
import capstone.data.repository.TeachingUnitRepository;
import io.quarkus.test.InjectMock;
import io.quarkus.test.junit.QuarkusTest;
import jakarta.inject.Inject;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;

import java.sql.Date;
import java.util.*;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;


class TeachingUnitServiceImplTest {

    @Mock
    TeachingUnitRepository teachingUnitRepository;

    @Mock
    LabEvaluationRepository labEvaluationRepository;

    @InjectMocks
    TeachingUnitServiceImpl teachingUnitService;

    @BeforeEach
    void setUp() {
        MockitoAnnotations.openMocks(this);
    }


    @Test
    void testExists_ReturnsTrue_WhenTeachingUnitExists() {
        String validCode = "X12720";
        TeachingUnit teachingUnit = new TeachingUnit();
        when(teachingUnitRepository.findByCode(validCode)).thenReturn(teachingUnit);

        Boolean result = teachingUnitService.exists(validCode);

        verify(teachingUnitRepository, times(1)).findByCode(validCode);
        assertTrue(result);
    }

    @Test
    void testExists_TeachingUnitDoesNotExist() {
        String invalidCode = "X12720";
        when(teachingUnitRepository.findByCode(invalidCode)).thenReturn(null);

        Boolean result = teachingUnitService.exists(invalidCode);

        verify(teachingUnitRepository, times(1)).findByCode(invalidCode);
        assertFalse(result);
    }

    @Test
    void testSaveTeachingUnit_DoesNotThrow_WhenNotExist() {
        String code = "X12720";
        String name = "Info fonda";
        TeachingUnit teachingUnit = new TeachingUnit(code, name);
        TeachingUnitCredentials teachingUnitToSave = new TeachingUnitCredentials(code, name);

        when(teachingUnitRepository.findByCode(code)).thenReturn(null);

        assertDoesNotThrow(() -> teachingUnitService.saveTeachingUnit(teachingUnitToSave));
        verify(teachingUnitRepository, times(1)).persist(teachingUnit);
    }

    @Test
    void testSaveTeachingUnit_ThrowsException_WhenAlreadyExists() {
        TeachingUnitCredentials credentials = new TeachingUnitCredentials("X12720", "Info fonde");

        when(teachingUnitRepository.findByCode("X12720")).thenReturn(new TeachingUnit("X12720", "Info fonda"));

        assertThrows(TeachingUnitAlreadyExistsException.class, () -> teachingUnitService.saveTeachingUnit(credentials));
        verify(teachingUnitRepository, never()).persist(new TeachingUnit("X12720", "Info fonda"));
    }

    @Test
    void testFindAll_ReturnsAllTeachingUnits() {
        List<TeachingUnit> units = Arrays.asList(
                new TeachingUnit("X12720", "Unit 1"),
                new TeachingUnit("X12721", "Unit 2")
        );

        when(teachingUnitRepository.listAll()).thenReturn(units);

        Collection<TeachingUnit> result = teachingUnitService.findAll();
        assertEquals(2, result.size());
        assertTrue(result.contains(new TeachingUnit("X12720", "Unit 1")));
        assertTrue(result.contains(new TeachingUnit("X12721", "Unit 2")));
        verify(teachingUnitRepository, times(1)).listAll();
    }

    @Test
    void testFindByCode_DoesNotThrow_WhenTheTeachingUnitExists() {
        TeachingUnit teachingUnit = new TeachingUnit("X12720", "Unit 1");

        when(teachingUnitRepository.findByCode("X12720")).thenReturn(teachingUnit);

        TeachingUnit result = assertDoesNotThrow(() -> teachingUnitService.findByCode("X12720"));
        assertEquals("X12720", result.getCode());
        assertEquals("Unit 1", result.getName());
        verify(teachingUnitRepository, times(2)).findByCode("X12720");
    }

    @Test
    void testFindByCode_ThrowsException_WhenTheTeachingUnitDoesNotExist() {
        when(teachingUnitRepository.findByCode("X12720")).thenReturn(null);

        assertThrows(TeachingUnitNotFoundException.class, () -> teachingUnitService.findByCode("X12720"));
        verify(teachingUnitRepository, times(1)).findByCode("X12720");
    }


    @Test
    void testGetUsers_DoesNotThrow_WhenTeachingUnitExists()  {
        // Arrange
        List<Users> users = new ArrayList<>();
        Users user1 = mock(Users.class);
        Users user2 = mock(Users.class);
        users.add(user1);
        users.add(user2);
        TeachingUnit teachingUnit = new TeachingUnit();
        teachingUnit.setUsers(users);

        when(teachingUnitRepository.findByCode("X12720")).thenReturn(teachingUnit);

        List<Users> result = (List<Users>) teachingUnitService.getUsers("X12720");

        assertNotNull(result);
        assertEquals(2, result.size());
        assertTrue(result.contains(user1));
        assertTrue(result.contains(user2));
        verify(teachingUnitRepository, times(2)).findByCode("X12720");
    }


    @Test
    void testGetUsers_ThrowsException_WhenTeachingUnitDoesNotExist() {
        when(teachingUnitRepository.findByCode("X12720")).thenReturn(null);

        assertThrows(TeachingUnitNotFoundException.class, () -> teachingUnitService.getUsers("X12720"));
        verify(teachingUnitRepository, times(1)).findByCode("X12720");
    }

    @Test
    void testRenameTeachingUnit_DoesNotThrow_WhenTeachingUnitExists() {
        TeachingUnit teachingUnit = mock(TeachingUnit.class);
        when(teachingUnitRepository.findByCode("X12720")).thenReturn(teachingUnit);

        teachingUnitService.renameTeachingUnit("X12720", "New-Name");

        verify(teachingUnitRepository, times(2)).findByCode("X12720");
        verify(teachingUnit, times(1)).setName("New-Name");
        verify(teachingUnitRepository, times(1)).persist(teachingUnit);
    }


    @Test
    void testRenameTeachingUnit_ThrowsException_WhenTeachingUnitDoesNotExist() {
        when(teachingUnitRepository.findByCode("X12720")).thenReturn(null);

        assertThrows(TeachingUnitNotFoundException.class, () -> teachingUnitService.renameTeachingUnit("X12720", "New-Name"));
        verify(teachingUnitRepository, times(1)).findByCode("X12720");
        verify(teachingUnitRepository, never()).persist(new TeachingUnit("X12720", "New-Name"));
    }



    @Test
    void testAddLabEvaluation_DoesNotThrow_WhenTheTeachingExists() {
        TeachingUnit teachingUnit = new TeachingUnit("X12720", "Unit 1");
        LabEvaluationCredentials labEvaluationCredentials = new LabEvaluationCredentials(1L, "Eval", new Date(1, 1, 1), new Date(1, 1, 2));

        when(teachingUnitRepository.findByCode("X12720")).thenReturn(teachingUnit);

        assertDoesNotThrow(() -> teachingUnitService.addLabEvaluation("X12720", labEvaluationCredentials));

        verify(labEvaluationRepository, times(1)).persist(any(LabEvaluation.class));
        verify(teachingUnitRepository, times(1)).persist(teachingUnit);
    }

    @Test
    void testAddLabEvaluation_ThrowsException_WhenTeachingDoesNotExist() {
        LabEvaluationCredentials labEvaluationCredentials = new LabEvaluationCredentials(1L, "Eval", new Date(1, 1, 1), new Date(1, 1, 2));

        when(teachingUnitRepository.findByCode("X12720")).thenReturn(null);

        assertThrows(TeachingUnitNotFoundException.class, () -> teachingUnitService.addLabEvaluation("X12720", labEvaluationCredentials));
        verify(labEvaluationRepository, never()).persist(any(LabEvaluation.class));
    }

    @Test
    void testFindAllLabEvaluations_DoesNotThrow_WhenTeachingUnitExists() throws TeachingUnitNotFoundException {
        TeachingUnit teachingUnit = mock(TeachingUnit.class);
        List<LabEvaluation> labEvaluations = Collections.singletonList(mock(LabEvaluation.class));

        when(teachingUnitRepository.findByCode("X12720")).thenReturn(teachingUnit);
        when(teachingUnit.getLabEvaluations()).thenReturn(labEvaluations);

        Collection<LabEvaluation> result = teachingUnitService.findAllLabEvaluations("X12720");

        verify(teachingUnitRepository, times(2)).findByCode("X12720");
        verify(teachingUnit, times(1)).getLabEvaluations();
        assertNotNull(result);
        assertEquals(1, result.size());
        assertTrue(result.contains(labEvaluations.get(0)));
    }

    @Test
    void testFindAllLabEvaluations_TeachingUnitNotFound() {
        TeachingUnit teachingUnit = mock(TeachingUnit.class);
        when(teachingUnitRepository.findByCode("X12720")).thenReturn(null);

        assertThrows(TeachingUnitNotFoundException.class, () -> teachingUnitService.findAllLabEvaluations("X12720"));
        verify(teachingUnitRepository, times(1)).findByCode("X12720");
        verify(teachingUnit, never()).getLabEvaluations();
    }
}