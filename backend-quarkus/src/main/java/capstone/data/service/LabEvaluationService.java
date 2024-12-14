package capstone.data.service;

import capstone.controller.credentials.GitProjectCredentials;
import capstone.core.labevaluation.GitProject;
import capstone.core.labevaluation.LabEvaluation;

import java.sql.Date;

public interface LabEvaluationService {
    Boolean renameLabEvaluation(Long id, String newName);

    Boolean updateLabEvaluationStartDate(Long id, Date newStartDate);

    Boolean updateLabEvaluationEndDate(Long id, Date newEndDate);

    Boolean addGitProject(Long id, GitProjectCredentials gitProjectCredentials);

    GitProject getGitProject(Long id);

    LabEvaluation findById(Long id);

    Boolean updateGitProject(Long id, GitProjectCredentials gitProjectCredentials);
}
