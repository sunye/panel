package capstone.controller;

import capstone.controller.credentials.GitProjectCredentials;
import capstone.controller.credentials.LabEvaluationCredentials;
import capstone.core.entity.labevaluation.GitProject;
import capstone.core.entity.labevaluation.LabEvaluation;
import capstone.core.service.LabEvaluationService;
import capstone.core.service.exception.labevaluation.LabEvaluationNotFoundException;
import capstone.core.service.exception.labevaluation.NoGitLabProjectConfiguredException;
import jakarta.inject.Inject;
import jakarta.ws.rs.*;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

import java.sql.Date;

/**
 * REST Controller for managing lab evaluations.
 * Provides endpoints to create, update, and retrieve lab evaluations and their associated Git projects.
 */
@Path("/api/labEvaluations")
@RequiredArgsConstructor
@Slf4j
public class LabEvaluationController {
    @Inject
    private LabEvaluationService labEvaluationService;


    /**
     * Renames a lab evaluation based on the provided ID and new name.
     *
     * @param id the ID of the lab evaluation to rename.
     * @param newName the new name for the lab evaluation.
     * @return a {@link Response} with status 200 if the renaming was successful,
     *         or 404 if the lab evaluation does not exist.
     */
    @PUT
    @Path("/{id}")
    @Produces(MediaType.APPLICATION_JSON)
    public Response rename(@PathParam("id") Long id, @QueryParam("newName") String newName) {
        log.info("rename with id: " + id + ", newName: " + newName);
        try{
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
     * @param id the ID of the lab evaluation to update.
     * @param newStartDate the new start date in {@link String} format (yyyy-MM-dd).
     * @return a {@link Response} with status 200 if the update was successful,
     *         or 404 if the lab evaluation does not exist,
     *         or 400 if the date format is invalid or if the new start date is later than the current end date.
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
     * @param id the ID of the lab evaluation to update.
     * @param newEndDate the new end date in {@link String} format (yyyy-MM-dd).
     * @return a {@link Response} with status 200 if the update was successful,
     *         or 404 if the lab evaluation does not exist,
     *         or 400 if the date format is invalid or the new end date is earlier than the current start date.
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
     * @return a {@link Response} containing a {@link GitProjectCredentials} object if found,
     *         or 404 status with details if no Git project or lab evaluation is found.
     */
    @GET
    @Path("/{id}/gitProject")
    @Produces(MediaType.APPLICATION_JSON)
    public Response getGitProject(@PathParam("id") Long id) {
        log.info("getGitProject with id: " + id);
        try {
            GitProject gitProject = labEvaluationService.getGitProject(id);
            GitProjectCredentials git = new GitProjectCredentials(gitProject.getGitProjectId(), gitProject.getDescription());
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
     * @param id the ID of the lab evaluation.
     * @param gitProjectCredentials the details of the Git project to associate.
     * @return a {@link Response} with status 200 if the Git project was successfully added,
     *         or 404 if the lab evaluation does not exist.
     */
    @POST
    @Path("/{id}/gitProject")
    @Consumes(MediaType.APPLICATION_JSON)
    @Produces(MediaType.APPLICATION_JSON)
    public Response addGitProject(@PathParam("id") Long id, GitProjectCredentials gitProjectCredentials) {
        log.info("addGitProject with id: " + id + ", git project id: " + gitProjectCredentials.getId() + ", git project description: "+gitProjectCredentials.getDescription());
        try{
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
     * @param id the ID of the lab evaluation.
     * @param gitProjectCredentials the updated details of the Git project.
     * @return a {@link Response} with status 200 if the Git project was successfully updated,
     *         or 404 if the lab evaluation does not exist.
     */
    @PUT
    @Path("/{id}/gitProject")
    @Consumes(MediaType.APPLICATION_JSON)
    @Produces(MediaType.APPLICATION_JSON)
    public Response updateGitProject(@PathParam("id") Long id, GitProjectCredentials gitProjectCredentials) {
        log.info("updateGitProject with id: " + id + ", git project id: " + gitProjectCredentials.getId() + ", git project description: "+gitProjectCredentials.getDescription());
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
     * @return a {@link Response} containing the lab evaluation details in {@link LabEvaluationCredentials},
     *         or 404 if the lab evaluation is not found.
     */
    @GET
    @Path("/{id}")
    @Produces(MediaType.APPLICATION_JSON)
    public Response getLabData(@PathParam("id") Long id) {
        log.info("get lab evaluation data for id :"+id);
        try {
            LabEvaluation labEvaluation = labEvaluationService.findById(id);
            LabEvaluationCredentials lab = new LabEvaluationCredentials(labEvaluation.getId(), labEvaluation.getName(), labEvaluation.getStartDate(), labEvaluation.getEndDate());
            return Response.ok(lab).build();
        } catch (LabEvaluationNotFoundException e) {
            log.warn(e.getMessage());
            return Response.status(Response.Status.NOT_FOUND).build();
        }
    }
}
