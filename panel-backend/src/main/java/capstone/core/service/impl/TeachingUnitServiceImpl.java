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
import jakarta.annotation.PostConstruct;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import jakarta.transaction.Transactional;


import java.util.Collection;

@ApplicationScoped
public class TeachingUnitServiceImpl implements TeachingUnitService {


    TeachingUnitRepository teachingUnitRepository;

    LabEvaluationRepository labEvaluationRepository;


    public TeachingUnitServiceImpl(TeachingUnitRepository teachingUnitRepository, LabEvaluationRepository labEvaluationRepository){
        this.teachingUnitRepository = teachingUnitRepository;
        this.labEvaluationRepository = labEvaluationRepository;
    }

    @PostConstruct
    @Transactional
    public void initializeService() {
        // Ne rien faire - les données seront initialisées à la première demande
        // Évite les problèmes de transaction lors du démarrage
    }
    
    @Transactional
    public void initializeDataIfNeeded() {
        // Vérifier si des données existent déjà
        if (teachingUnitRepository.count() == 0) {
            for (int i = 1; i <= 5; i++) {
                teachingUnitRepository.persist(new TeachingUnit("X2272" + i, "Intitulé de l'UE X2272" + i));
            }
        }
    }

    @Override
    public Boolean exists(String code) {
        return teachingUnitRepository.findByCode(code) != null;
    }


    @Override
    @Transactional
    public void saveTeachingUnit(TeachingUnitCredentials teachingUnit) throws TeachingUnitAlreadyExistsException {
        String code = teachingUnit.getCode();
        String name = teachingUnit.getName();
        if(exists(code)){
            throw new TeachingUnitAlreadyExistsException(code);
        }
        TeachingUnit teachingUnitToSave = new TeachingUnit(code, name);
        teachingUnitRepository.persist(teachingUnitToSave);
    }

    @Override
    public Collection<TeachingUnit> findAll() {
        initializeDataIfNeeded();
        return teachingUnitRepository.listAll();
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
    @Transactional
    public void renameTeachingUnit(String code, String newName) throws TeachingUnitNotFoundException {
        if(!exists(code)) {
            throw new TeachingUnitNotFoundException(code);
        }
        TeachingUnit teachingUnit = teachingUnitRepository.findByCode(code);
        teachingUnit.setName(newName);
        teachingUnitRepository.persist(teachingUnit);
    }

    @Override
    @Transactional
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

        labEvaluationRepository.persist(labEvaluation);
        teachingUnit.getLabEvaluations().add(labEvaluation);
        teachingUnitRepository.persist(teachingUnit);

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
