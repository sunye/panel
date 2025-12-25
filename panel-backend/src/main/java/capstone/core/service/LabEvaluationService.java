package capstone.core.service;

import capstone.controller.credentials.GitProjectCredentials;
import capstone.core.entity.labevaluation.GitProject;
import capstone.core.entity.labevaluation.LabEvaluation;
import capstone.core.service.exception.labevaluation.NoGitLabProjectConfiguredException;
import capstone.core.service.exception.labevaluation.LabEvaluationNotFoundException;

import java.sql.Date;

public interface LabEvaluationService {

    /**
     * Rename a lab evaluation
     * @param id, id of the lab evaluation
     * @param newName, the new name of the lab evaluation
     * @throws LabEvaluationNotFoundException if id does not correspond to any lab evaluation
     */
    void renameLabEvaluation(Long id, String newName);


    /**
     * Change the start date of the lab evaluation.
     * @param id, the id of the lab evaluation
     * @param newStartDate, the new start date of the lab evaluation
     * @throws LabEvaluationNotFoundException if id does not correspond to any lab evaluation
     * @throws IllegalArgumentException if the new start id not earlier than the end date of the lab evaluation
     */
    void updateLabEvaluationStartDate(Long id, Date newStartDate);

    /**
     * Change the end date of the lab evaluation.
     * @param id, the id of the lab evaluation
     * @param newEndDate, the new end date of the lab evaluation
     * @throws LabEvaluationNotFoundException if id does not correspond to any lab evaluation
     * @throws IllegalArgumentException if the new end id not later than the start date of the lab evaluation
     */
    void updateLabEvaluationEndDate(Long id, Date newEndDate);

    /**
     * Set a git project for a lab evaluation
     * @param id, the id of the lab evaluation
     * @param gitProjectCredentials, the credentials of the git project
     * @throws LabEvaluationNotFoundException if id does not correspond to any lab evaluation
     */
    void addGitProject(Long id, GitProjectCredentials gitProjectCredentials);


    /**
     * Get the git project of a lab evaluation
     * @param id, the id of the lab evaluation
     * @return the git project of the lab evaluation corresponding to the id
     * @throws LabEvaluationNotFoundException if id does not correspond to any lab evaluation
     * @throws NoGitLabProjectConfiguredException if there is not a gitlab project configured for the lab evaluation
     */
    GitProject getGitProject(Long id);

    /**
     * Get a lab evaluation
     * @param id, the id of the lab evaluation
     * @return lab evaluation corresponding to the id
     * @throws LabEvaluationNotFoundException if id does not correspond to any lab evaluation
     */
    LabEvaluation findById(Long id);

    /**
     * Change the git project of a lab evaluation
     * @param id, the id of the lab evaluation
     * @param gitProjectCredentials, the credentials of the new git project
     * @throws LabEvaluationNotFoundException if id does not correspond to any lab evaluation
     */
    void updateGitProject(Long id, GitProjectCredentials gitProjectCredentials);
}
