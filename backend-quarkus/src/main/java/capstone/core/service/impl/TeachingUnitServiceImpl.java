package capstone.core.service.impl;

import capstone.controller.credentials.LabEvaluationCredentials;
import capstone.controller.credentials.TeachingUnitCredentials;
import capstone.core.entity.labevaluation.LabEvaluation;
import capstone.core.service.TeachingUnitService;
import capstone.core.service.exception.teachingunit.TeachingUnitAlreadyExistsException;
import capstone.core.service.exception.teachingunit.TeachingUnitNotFoundException;
import capstone.core.entity.teachingunit.TeachingUnit;
import capstone.core.entity.user.Users;
import capstone.data.repository.LabEvaluationRepository;
import capstone.data.repository.TeachingUnitRepository;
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
            teachingUnitRepository.save(new TeachingUnit("X2272"+i,"Intitulé de l'UE X2272"+i));
        }
    }
    @Override
    public Boolean exists(String code) {
        return teachingUnitRepository.findByCode(code) != null;
    }


    @Override
    public void saveTeachingUnit(TeachingUnitCredentials teachingUnit) throws TeachingUnitAlreadyExistsException {
        String code = teachingUnit.getCode();
        String name = teachingUnit.getName();
        if(exists(code)){
            throw new TeachingUnitAlreadyExistsException(code);
        }
        TeachingUnit teachingUnitToSave = new TeachingUnit(code, name);
        teachingUnitRepository.save(teachingUnitToSave);
    }

    @Override
    public Collection<TeachingUnit> findAll() {
        return teachingUnitRepository.findAll();
    }

    @Override
    public TeachingUnit findByCode(String code) throws TeachingUnitNotFoundException {
        if(!exists(code)){
            throw new TeachingUnitNotFoundException(code);
        }
        return teachingUnitRepository.findByCode(code);
    }

    @Override
    public Collection<Users> getUsers(String code) throws TeachingUnitNotFoundException {
        if(!exists(code)) {
            throw new TeachingUnitNotFoundException(code);
        }
        TeachingUnit teachingUnit = teachingUnitRepository.findByCode(code);
        return teachingUnit.getUsers();
    }

    @Override
    public void renameTeachingUnit(String code, String newName) throws TeachingUnitNotFoundException {
        if(!exists(code)) {
            throw new TeachingUnitNotFoundException(code);
        }
        TeachingUnit teachingUnit = teachingUnitRepository.findByCode(code);
        teachingUnit.setName(newName);
        teachingUnitRepository.save(teachingUnit);
    }

    @Override
    public void addLabEvaluation(String code, LabEvaluationCredentials labEvaluationCredentials) throws TeachingUnitNotFoundException {
        if(!exists(code)) {
            throw new TeachingUnitNotFoundException(code);
        }

        TeachingUnit teachingUnit =  teachingUnitRepository.findByCode(code);
        LabEvaluation labEvaluation = new LabEvaluation();
        labEvaluation.setName(labEvaluationCredentials.getName());
        labEvaluation.setStartDate(labEvaluationCredentials.getStartDate());
        labEvaluation.setEndDate(labEvaluationCredentials.getEndDate());
        labEvaluation.setTeachingUnit(teachingUnit);

        labEvaluationRepository.save(labEvaluation);
        teachingUnit.getLabEvaluations().add(labEvaluation);
        teachingUnitRepository.save(teachingUnit);

    }

    @Override
    public Collection<LabEvaluation> findAllLabEvaluations(String code) throws TeachingUnitNotFoundException {
        if(! exists(code)) {
            throw new TeachingUnitNotFoundException(code);
        }
        TeachingUnit teachingUnit =  teachingUnitRepository.findByCode(code);
        return teachingUnit.getLabEvaluations();
    }
}
