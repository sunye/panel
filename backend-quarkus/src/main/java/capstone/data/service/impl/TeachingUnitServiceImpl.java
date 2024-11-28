package capstone.data.service.impl;

import capstone.controller.credentials.LabEvaluationCredentials;
import capstone.controller.credentials.TeachingUnitCredentials;
import capstone.core.labevaluation.LabEvaluation;
import capstone.core.teachingunit.TeachingUnit;
import capstone.core.user.Users;
import capstone.data.repository.LabEvaluationRepository;
import capstone.data.repository.TeachingUnitRepository;
import capstone.data.service.TeachingUnitService;
import jakarta.enterprise.context.ApplicationScoped;


import java.util.Collection;

@ApplicationScoped
public class TeachingUnitServiceImpl implements TeachingUnitService {
    private TeachingUnitRepository teachingUnitRepository;

    private final LabEvaluationRepository labEvaluationRepository;

    /**
     * Constructor of a UserServiceImpl
     * @param teachingUnitRepository teachingUnitRepository field
     */
    public TeachingUnitServiceImpl(TeachingUnitRepository teachingUnitRepository, LabEvaluationRepository labEvaluationRepository){
        this.teachingUnitRepository = teachingUnitRepository;
        this.labEvaluationRepository = labEvaluationRepository;
        for (int i = 1 ; i <= 5 ; i++) {
            teachingUnitRepository.save(new TeachingUnit("X2272"+i,"intitulé"+i));
        }
    }
    @Override
    public Boolean isInRepository(String code) {
        return teachingUnitRepository.findByCode(code) != null;
    }

    @Override
    public TeachingUnit saveTeachingUnit(TeachingUnitCredentials teachingUnit) {
        TeachingUnit teachingUnitToSave = new TeachingUnit(teachingUnit.getCode(),teachingUnit.getName());
        return teachingUnitRepository.save(teachingUnitToSave);
    }

    @Override
    public Collection<TeachingUnit> findAll() {
        return teachingUnitRepository.findAll();
    }

    @Override
    public TeachingUnit findByCode(String code) {
        return teachingUnitRepository.findByCode(code);
    }

    @Override
    public Collection<Users> getUsers(String code) {
        TeachingUnit teachingUnit = teachingUnitRepository.findByCode(code);
        if(teachingUnit != null) {
            return teachingUnit.getUsers();
        }
        return null;
    }

    @Override
    public Boolean renameTeachingUnit(String code, String newName) {
        TeachingUnit teachingUnit = teachingUnitRepository.findByCode(code);
        if(teachingUnit != null) {
            teachingUnit.setName(newName);
            teachingUnitRepository.save(teachingUnit);
            return true;
        }
        return false;
    }

    @Override
    public Boolean addLabEvaluation(String code, LabEvaluationCredentials labEvaluationCredentials) {
        TeachingUnit teachingUnit =  teachingUnitRepository.findByCode(code);
        if(teachingUnit != null) {
            LabEvaluation labEvaluation = new LabEvaluation();
            labEvaluation.setName(labEvaluationCredentials.getName());
            labEvaluation.setStartDate(labEvaluationCredentials.getStartDate());
            labEvaluation.setEndDate(labEvaluationCredentials.getEndDate());
            labEvaluation.setTeachingUnit(teachingUnit);

            labEvaluationRepository.save(labEvaluation);
            teachingUnit.getLabEvaluations().add(labEvaluation);
            teachingUnitRepository.save(teachingUnit);
            return true;
        }
        return false;
    }

    @Override
    public Collection<LabEvaluation> findAllLabEvaluations(String code) {
        TeachingUnit teachingUnit =  teachingUnitRepository.findByCode(code);
        if(teachingUnit != null) {
            return teachingUnit.getLabEvaluations();
        }
        return null;
    }
}
