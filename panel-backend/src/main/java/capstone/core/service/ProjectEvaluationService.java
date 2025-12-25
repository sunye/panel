package capstone.core.service;

import capstone.controller.credentials.CreateEvaluationRequest;
import capstone.controller.credentials.CreateEvaluationResponse;
import capstone.core.service.exception.labevaluation.LabEvaluationNotFoundException;
import capstone.core.service.exception.teachingunit.TeachingUnitNotFoundException;
import capstone.core.service.exception.user.UserNotFoundException;

/**
 * Service for managing project evaluations with GitLab integration
 */
public interface ProjectEvaluationService {

    /**
     * Create a new lab evaluation with student groups and GitLab projects.
     * This method implements the full use case:
     * 1. Creates the LabEvaluation entity
     * 2. Forms student groups (random or manual based on groupCreationMode)
     * 3. Creates a GitLab group for the evaluation
     * 4. Creates GitLab projects for each student group (or forks from reference project)
     * 5. Adds teacher as owner and students as developers to their respective projects
     * 
     * @param request the request containing evaluation details, group configuration, and student assignments
     * @param teacherUsername the username of the teacher creating the evaluation
     * @return response containing evaluation ID, GitLab group URL, and created student groups with project URLs
     * @throws UserNotFoundException if teacher or any student username not found
     * @throws TeachingUnitNotFoundException if teaching unit code not found
     * @throws LabEvaluationNotFoundException if reference project ID not found
     * @throws IllegalArgumentException if request validation fails (e.g., invalid group size, manual groups with random mode)
     * @throws Exception if GitLab API calls fail
     */
    CreateEvaluationResponse createEvaluationWithGroups(CreateEvaluationRequest request, String teacherUsername) throws Exception;
}
