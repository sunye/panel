package capstone.controller;

import capstone.controller.credentials.CreateEvaluationRequest;
import capstone.controller.credentials.CreateEvaluationResponse;
import capstone.controller.credentials.GitProjectCredentials;
import capstone.controller.credentials.LabEvaluationCredentials;
import capstone.core.entity.labevaluation.GitProject;
import capstone.core.entity.labevaluation.LabEvaluation;
import capstone.core.service.LabEvaluationService;
import capstone.core.service.ProjectEvaluationService;
import capstone.core.service.exception.labevaluation.LabEvaluationNotFoundException;
import capstone.core.service.exception.labevaluation.NoGitLabProjectConfiguredException;
import jakarta.inject.Inject;
import jakarta.ws.rs.*;
import jakarta.ws.rs.core.Context;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;
import jakarta.ws.rs.core.SecurityContext;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

import java.sql.Date;

/**
 * REST Controller for managing lab evaluations.
 * Provides endpoints to create, update, and retrieve lab evaluations and their
 * associated Git projects.
 */
@Path("/api/labEvaluations")
@RequiredArgsConstructor
@Slf4j
public class LabEvaluationController {
    @Inject
    private LabEvaluationService labEvaluationService;

    @Inject
    private ProjectEvaluationService projectEvaluationService;

    /**
     * Creates a new lab evaluation with student groups and GitLab projects.
     * This endpoint implements the full use case from the UML diagram:
     * - Creates the evaluation
     * - Forms student groups (random or manual)
     * - Creates a GitLab group
     * - Creates GitLab projects for each student group
     * - Adds permissions (teacher as owner, students as developers)
     *
     * @param request         the request containing evaluation details and group
     *                        configuration
     * @param securityContext the security context to extract the authenticated
     *                        teacher username
     * @return a {@link Response} with status 201 and the created evaluation
     *         details,
     *         or appropriate error status (400, 404, 500)
     */
    @POST
    @Path("/with-groups")
    @Consumes(MediaType.APPLICATION_JSON)
    @Produces(MediaType.APPLICATION_JSON)
    public Response createEvaluationWithGroups(CreateEvaluationRequest request,
            @Context SecurityContext securityContext) {
        // Temporary fix for testing: use teacherUsername from request if provided,
        // otherwise from security context
        String teacherUsername = request.getTeacherUsername();
        if (teacherUsername == null && securityContext.getUserPrincipal() != null) {
            teacherUsername = securityContext.getUserPrincipal().getName();
        }
        log.info("Creating evaluation '{}' with groups for teacher '{}'", request.getName(), teacherUsername);

        try {
            CreateEvaluationResponse response = projectEvaluationService.createEvaluationWithGroups(request,
                    teacherUsername);
            return Response.status(Response.Status.CREATED).entity(response).build();
        } catch (IllegalArgumentException e) {
            log.warn("Bad request: {}", e.getMessage());
            return Response.status(Response.Status.BAD_REQUEST)
                    .entity("{\"error\":\"" + e.getMessage() + "\"}")
                    .build();
        } catch (Exception e) {
            log.error("Error creating evaluation with groups", e);
            log.error("Request details: name={}, teachingUnit={}, groupMode={}",
                    request.getName(), request.getTeachingUnitCode(), request.getGroupCreationMode());
            return Response.status(Response.Status.INTERNAL_SERVER_ERROR)
                    .entity("{\"error\":\"Failed to create evaluation: " + e.getMessage() + "\", \"type\":\""
                            + e.getClass().getSimpleName() + "\"}")
                    .build();
        }
    }

    /**
     * Renames a lab evaluation based on the provided ID and new name.
     *
     * @param id      the ID of the lab evaluation to rename.
     * @param newName the new name for the lab evaluation.
     * @return a {@link Response} with status 200 if the renaming was successful,
     *         or 404 if the lab evaluation does not exist.
     */
    @PUT
    @Path("/{id}")
    @Produces(MediaType.APPLICATION_JSON)
    public Response rename(@PathParam("id") Long id, @QueryParam("newName") String newName) {
        log.info("rename with id: " + id + ", newName: " + newName);
        try {
            labEvaluationService.renameLabEvaluation(id, newName);
            return Response.ok(true).build();
        } catch (LabEvaluationNotFoundException e) {
            log.warn(e.getMessage());
            return Response.status(Response.Status.NOT_FOUND).build();
        }
    }

    /**
     * Updates the start date of a lab evaluation.
     *
     * @param id           the ID of the lab evaluation to update.
     * @param newStartDate the new start date in {@link String} format (yyyy-MM-dd).
     * @return a {@link Response} with status 200 if the update was successful,
     *         or 404 if the lab evaluation does not exist,
     *         or 400 if the date format is invalid or if the new start date is
     *         later than the current end date.
     */
    @PUT
    @Path("/{id}/startDate")
    @Produces(MediaType.APPLICATION_JSON)
    public Response updateStartDate(@PathParam("id") Long id, @QueryParam("newStartDate") String newStartDate) {
        log.info("updateStartDate with id: " + id + ", newStartDate: " + newStartDate);
        try {
            labEvaluationService.updateLabEvaluationStartDate(id, Date.valueOf(newStartDate));
            return Response.ok(true).build();
        } catch (LabEvaluationNotFoundException e) {
            log.warn(e.getMessage());
            return Response.status(Response.Status.NOT_FOUND).build();
        } catch (IllegalArgumentException e) {
            log.warn(e.getMessage());
            return Response.status(Response.Status.BAD_REQUEST).build();
        }
    }

    /**
     * Updates the end date of a lab evaluation.
     *
     * @param id         the ID of the lab evaluation to update.
     * @param newEndDate the new end date in {@link String} format (yyyy-MM-dd).
     * @return a {@link Response} with status 200 if the update was successful,
     *         or 404 if the lab evaluation does not exist,
     *         or 400 if the date format is invalid or the new end date is earlier
     *         than the current start date.
     */
    @PUT
    @Path("/{id}/endDate")
    @Produces(MediaType.APPLICATION_JSON)
    public Response updateEndDate(@PathParam("id") Long id, @QueryParam("newEndDate") String newEndDate) {
        log.info("updateEndDate with id: " + id + ", newEndDate: " + newEndDate);
        try {
            labEvaluationService.updateLabEvaluationEndDate(id, Date.valueOf(newEndDate));
            return Response.ok(true).build();
        } catch (LabEvaluationNotFoundException e) {
            log.warn(e.getMessage());
            return Response.status(Response.Status.NOT_FOUND).build();
        } catch (IllegalArgumentException e) {
            log.warn(e.getMessage());
            return Response.status(Response.Status.BAD_REQUEST).build();
        }
    }

    /**
     * Retrieves the associated Git project for a specific lab evaluation.
     *
     * @param id the ID of the lab evaluation.
     * @return a {@link Response} containing a {@link GitProjectCredentials} object
     *         if found,
     *         or 404 status with details if no Git project or lab evaluation is
     *         found.
     */
    @GET
    @Path("/{id}/gitProject")
    @Produces(MediaType.APPLICATION_JSON)
    public Response getGitProject(@PathParam("id") Long id) {
        log.info("getGitProject with id: " + id);
        try {
            GitProject gitProject = labEvaluationService.getGitProject(id);
            GitProjectCredentials git = new GitProjectCredentials(gitProject.getGitProjectId(),
                    gitProject.getDescription());
            return Response.ok(git).build();
        } catch (LabEvaluationNotFoundException e) {
            log.warn(e.getMessage());
            return Response.status(Response.Status.NOT_FOUND)
                    .entity("{\"details\":\"LabEvaluation\" }")
                    .build();
        } catch (NoGitLabProjectConfiguredException e) {
            log.warn(e.getMessage());
            return Response.status(Response.Status.NOT_FOUND)
                    .entity("{\"details\":\"GitProject\" }")
                    .build();
        }
    }

    /**
     * Associates a new Git project with a lab evaluation.
     *
     * @param id                    the ID of the lab evaluation.
     * @param gitProjectCredentials the details of the Git project to associate.
     * @return a {@link Response} with status 200 if the Git project was
     *         successfully added,
     *         or 404 if the lab evaluation does not exist.
     */
    @POST
    @Path("/{id}/gitProject")
    @Consumes(MediaType.APPLICATION_JSON)
    @Produces(MediaType.APPLICATION_JSON)
    public Response addGitProject(@PathParam("id") Long id, GitProjectCredentials gitProjectCredentials) {
        log.info("addGitProject with id: " + id + ", git project id: " + gitProjectCredentials.getId()
                + ", git project description: " + gitProjectCredentials.getDescription());
        try {
            labEvaluationService.addGitProject(id, gitProjectCredentials);
            return Response.ok(true).build();
        } catch (LabEvaluationNotFoundException e) {
            log.warn(e.getMessage());
            return Response.status(Response.Status.NOT_FOUND).build();
        }
    }

    /**
     * Updates an existing Git project associated with a lab evaluation.
     *
     * @param id                    the ID of the lab evaluation.
     * @param gitProjectCredentials the updated details of the Git project.
     * @return a {@link Response} with status 200 if the Git project was
     *         successfully updated,
     *         or 404 if the lab evaluation does not exist.
     */
    @PUT
    @Path("/{id}/gitProject")
    @Consumes(MediaType.APPLICATION_JSON)
    @Produces(MediaType.APPLICATION_JSON)
    public Response updateGitProject(@PathParam("id") Long id, GitProjectCredentials gitProjectCredentials) {
        log.info("updateGitProject with id: " + id + ", git project id: " + gitProjectCredentials.getId()
                + ", git project description: " + gitProjectCredentials.getDescription());
        try {
            labEvaluationService.updateGitProject(id, gitProjectCredentials);
            return Response.ok(true).build();
        } catch (LabEvaluationNotFoundException e) {
            log.warn(e.getMessage());
            return Response.status(Response.Status.NOT_FOUND).build();
        }
    }

    /**
     * Retrieves the data of a specific lab evaluation.
     *
     * @param id the ID of the lab evaluation to retrieve.
     * @return a {@link Response} containing the lab evaluation details in
     *         {@link LabEvaluationCredentials},
     *         or 404 if the lab evaluation is not found.
     */
    @GET
    @Path("/{id}")
    @Produces(MediaType.APPLICATION_JSON)
    public Response getLabData(@PathParam("id") Long id) {
        log.info("get lab evaluation data for id :" + id);
        try {
            LabEvaluation labEvaluation = labEvaluationService.findById(id);
            LabEvaluationCredentials lab = new LabEvaluationCredentials(labEvaluation.getId(), labEvaluation.getName(),
                    labEvaluation.getStartDate(), labEvaluation.getEndDate());
            return Response.ok(lab).build();
        } catch (LabEvaluationNotFoundException e) {
            log.warn(e.getMessage());
            return Response.status(Response.Status.NOT_FOUND).build();
        }
    }
}
