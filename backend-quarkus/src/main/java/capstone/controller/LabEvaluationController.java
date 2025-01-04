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

@Path("/api/labEvaluations")
@RequiredArgsConstructor
@Slf4j
public class LabEvaluationController {
    @Inject
    private LabEvaluationService labEvaluationService;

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
