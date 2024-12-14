package capstone.data.service.impl;

import capstone.controller.credentials.GitProjectCredentials;
import capstone.core.labevaluation.GitProject;
import capstone.core.labevaluation.LabEvaluation;
import capstone.data.repository.GitProjectRepository;
import capstone.data.repository.LabEvaluationRepository;
import capstone.data.service.LabEvaluationService;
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

    @Override
    public Boolean renameLabEvaluation(Long id, String newName) {
        Optional<LabEvaluation> labEvaluationOptional = labEvaluationRepository.findById(id);
        if(labEvaluationOptional.isPresent()) {
            LabEvaluation labEvaluation = labEvaluationOptional.get();
            labEvaluation.setName(newName);
            labEvaluationRepository.save(labEvaluation);
            return true;
        }
        // TODO: throw exception
        return false;
    }

    @Override
    public Boolean updateLabEvaluationStartDate(Long id, Date newStartDate) {
        Optional<LabEvaluation> labEvaluationOptional = labEvaluationRepository.findById(id);
        if(labEvaluationOptional.isPresent()) {
            LabEvaluation labEvaluation = labEvaluationOptional.get();
            Date endDate = labEvaluation.getEndDate();
            // TODO: throw exception if its the case
            if(newStartDate.after(endDate)) {
                return false;
            } else {
                labEvaluation.setStartDate(newStartDate);
                labEvaluationRepository.save(labEvaluation);
                return true;
            }
        }
        // TODO: throw exception
        return false;
    }

    @Override
    public Boolean updateLabEvaluationEndDate(Long id, Date newEndDate) {
        Optional<LabEvaluation> labEvaluationOptional = labEvaluationRepository.findById(id);
        if(labEvaluationOptional.isPresent()) {
            LabEvaluation labEvaluation = labEvaluationOptional.get();
            Date startDate = labEvaluation.getStartDate();
            // TODO: throw exception if its the case
            if(newEndDate.before(startDate)) {
                return false;
            } else {
                labEvaluation.setEndDate(newEndDate);
                labEvaluationRepository.save(labEvaluation);
                return true;
            }
        }
        // TODO: throw exception
        return false;
    }

    @Override
    public Boolean addGitProject(Long id, GitProjectCredentials gitProjectCredentials) {
        Optional<LabEvaluation> labEvaluationOptional = labEvaluationRepository.findById(id);
        if(labEvaluationOptional.isPresent()) {
            LabEvaluation labEvaluation = labEvaluationOptional.get();
            GitProject gitProject = new GitProject();
            gitProject.setGitProjectId(gitProjectCredentials.getId());
            gitProject.setDescription(gitProjectCredentials.getDescription());
            gitProject.setLabEvaluation(labEvaluation);
            gitProjectRepository.save(gitProject);

            labEvaluation.setGitProject(gitProject);
            labEvaluationRepository.save(labEvaluation);
            return true;
        }
        // TODO: throw exception
        return false;
    }

    @Override
    public Boolean updateGitProject(Long id, GitProjectCredentials gitProjectCredentials) {
        Optional<LabEvaluation> labEvaluationOptional = labEvaluationRepository.findById(id);
        if(labEvaluationOptional.isPresent()) {
            LabEvaluation labEvaluation = labEvaluationOptional.get();
            Optional<GitProject> gitProjectOptional = gitProjectRepository.findById(labEvaluation.getGitProject().getId());
            if(gitProjectOptional.isPresent()){
                GitProject gitProject = gitProjectOptional.get();

                gitProject.setGitProjectId(gitProjectCredentials.getId());
                gitProject.setDescription(gitProjectCredentials.getDescription());
                gitProject.setLabEvaluation(labEvaluation);
                gitProjectRepository.save(gitProject);

                labEvaluation.setGitProject(gitProject);
                labEvaluationRepository.save(labEvaluation);
            }
            return true;
        }
        // TODO: throw exception
        return false;
    }

    @Override
    public GitProject getGitProject(Long id) {
        Optional<LabEvaluation> labEvaluationOptional = labEvaluationRepository.findById(id);
        if(labEvaluationOptional.isPresent()) {
            LabEvaluation labEvaluation = labEvaluationOptional.get();
            if(labEvaluation.getGitProject() == null) {
                return new GitProject();
            } else {
                return labEvaluation.getGitProject();
            }
        }else {
            // TODO: throw exception
            return new GitProject();
        }
    }

    @Override
    public LabEvaluation findById(Long id) {
        Optional<LabEvaluation> labEvaluationOptional = labEvaluationRepository.findById(id);
        return labEvaluationOptional.orElse(null);
    }
}
