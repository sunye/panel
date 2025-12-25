package capstone.core.service.impl;

import capstone.controller.credentials.GitProjectCredentials;
import capstone.core.entity.labevaluation.GitProject;
import capstone.core.entity.labevaluation.LabEvaluation;
import capstone.core.service.exception.labevaluation.NoGitLabProjectConfiguredException;
import capstone.data.repository.GitProjectRepository;
import capstone.data.repository.LabEvaluationRepository;
import capstone.core.service.LabEvaluationService;
import capstone.core.service.exception.labevaluation.LabEvaluationNotFoundException;
import jakarta.enterprise.context.ApplicationScoped;

import java.sql.Date;
import java.util.Optional;

@ApplicationScoped
public class LabEvaluationServiceImpl implements LabEvaluationService {
    private LabEvaluationRepository labEvaluationRepository;

    private GitProjectRepository gitProjectRepository;

    public LabEvaluationServiceImpl(LabEvaluationRepository labEvaluationRepository, GitProjectRepository gitProjectRepository) {
        this.labEvaluationRepository = labEvaluationRepository;
        this.gitProjectRepository = gitProjectRepository;
    }

    private Boolean exists(Long id) {
        return labEvaluationRepository.findById(id) != null;
    }

    @Override
    public void renameLabEvaluation(Long id, String newName) throws LabEvaluationNotFoundException {
        if(!exists(id)) {
            throw new LabEvaluationNotFoundException(id);
        }
        LabEvaluation labEvaluation = labEvaluationRepository.findById(id);
        labEvaluation.setName(newName);
        labEvaluationRepository.persist(labEvaluation);
    }


    @Override
    public void updateLabEvaluationStartDate(Long id, Date newStartDate) throws LabEvaluationNotFoundException, IllegalArgumentException {
        if(!exists(id)) {
            throw new LabEvaluationNotFoundException(id);
        }

        LabEvaluation labEvaluation = labEvaluationRepository.findById(id);
        Date endDate = labEvaluation.getEndDate();
        if(newStartDate.after(endDate)) {
            throw new IllegalArgumentException("The new start date must be earlier than the end date");
        }

        labEvaluation.setStartDate(newStartDate);
        labEvaluationRepository.persist(labEvaluation);

    }


    @Override
    public void updateLabEvaluationEndDate(Long id, Date newEndDate) throws LabEvaluationNotFoundException, IllegalArgumentException {
        if(!exists(id)) {
            throw new LabEvaluationNotFoundException(id);
        }

        LabEvaluation labEvaluation = labEvaluationRepository.findById(id);
        Date startDate = labEvaluation.getStartDate();
        if(newEndDate.before(startDate)) {
            throw new IllegalArgumentException("The new end date must be later than the start date");
        }

        labEvaluation.setEndDate(newEndDate);
        labEvaluationRepository.persist(labEvaluation);
    }

    @Override
    public void addGitProject(Long id, GitProjectCredentials gitProjectCredentials) throws LabEvaluationNotFoundException {
        if(!exists(id)) {
            throw new LabEvaluationNotFoundException(id);
        }

        LabEvaluation labEvaluation = labEvaluationRepository.findById(id);
        GitProject gitProject = new GitProject();
        gitProject.setGitProjectId(gitProjectCredentials.getId());
        gitProject.setDescription(gitProjectCredentials.getDescription());
        gitProjectRepository.persist(gitProject);

        labEvaluation.setReferenceProject(gitProject);
        labEvaluationRepository.persist(labEvaluation);
    }

    @Override
    public void updateGitProject(Long id, GitProjectCredentials gitProjectCredentials) throws LabEvaluationNotFoundException {
        if(!exists(id)) {
            throw new LabEvaluationNotFoundException(id);
        }
        LabEvaluation labEvaluation = labEvaluationRepository.findById(id);

        GitProject gitProject = labEvaluation.getReferenceProject();
        gitProject.setGitProjectId(gitProjectCredentials.getId());
        gitProject.setDescription(gitProjectCredentials.getDescription());
        labEvaluation.setReferenceProject(gitProject);
        gitProjectRepository.persist(gitProject);

        labEvaluationRepository.persist(labEvaluation);
    }

    @Override
    public GitProject getGitProject(Long id) throws LabEvaluationNotFoundException, NoGitLabProjectConfiguredException {
        if(!exists(id)) {
            throw new LabEvaluationNotFoundException(id);
        }

        LabEvaluation labEvaluation = labEvaluationRepository.findById(id);
        GitProject gitProject =  labEvaluation.getReferenceProject();
        if(gitProject == null) {
            throw new NoGitLabProjectConfiguredException(id);
        }
        return gitProject;
    }

    @Override
    public LabEvaluation findById(Long id) throws LabEvaluationNotFoundException {
        if(!exists(id)) {
            throw new LabEvaluationNotFoundException(id);
        }
        LabEvaluation labEvaluation = labEvaluationRepository.findById(id);
        return labEvaluation;
    }
}
