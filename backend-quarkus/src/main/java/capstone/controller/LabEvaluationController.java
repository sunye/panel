package capstone.controller;

import capstone.controller.credentials.GitProjectCredentials;
import capstone.controller.credentials.LabEvaluationCredentials;
import capstone.core.labevaluation.GitProject;
import capstone.core.labevaluation.LabEvaluation;
import capstone.data.service.LabEvaluationService;
import capstone.data.service.exception.LabEvaluationNotFoundException;
import capstone.data.service.exception.NoGitLabProjectConfiguredException;
import jakarta.inject.Inject;
import jakarta.ws.rs.*;
import jakarta.ws.rs.core.MediaType;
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
    public boolean rename(@PathParam("id") Long id, @QueryParam("newName") String newName) {
        log.info("rename with id: " + id + ", newName: " + newName);
        try{
            labEvaluationService.renameLabEvaluation(id, newName);
            return true;
        } catch (LabEvaluationNotFoundException e) {
            log.warn(e.getMessage());
            return false;
        }
    }
    @PUT
    @Path("/{id}/startDate")
    @Produces(MediaType.APPLICATION_JSON)
    public boolean updateStartDate(@PathParam("id") Long id, @QueryParam("newStartDate") String newStartDate) {
        log.info("updateStartDate with id: " + id + ", newStartDate: " + newStartDate);
        try {
            labEvaluationService.updateLabEvaluationStartDate(id, Date.valueOf(newStartDate));
            return true;
        } catch (LabEvaluationNotFoundException e) {
            log.warn(e.getMessage());
            return false;
        } catch (IllegalArgumentException e) {
            log.warn(e.getMessage());
            return false;
        }
    }

    @PUT
    @Path("/{id}/endDate")
    @Produces(MediaType.APPLICATION_JSON)
    public boolean updateEndDate(@PathParam("id") Long id, @QueryParam("newEndDate") String newEndDate) {
        log.info("updateEndDate with id: " + id + ", newEndDate: " + newEndDate);
        try {
            labEvaluationService.updateLabEvaluationEndDate(id, Date.valueOf(newEndDate));
            return true;
        } catch (LabEvaluationNotFoundException e) {
            log.warn(e.getMessage());
            return false;
        } catch (IllegalArgumentException e) {
            log.warn(e.getMessage());
            return false;
        }
    }

    @GET
    @Path("/{id}/gitProject")
    @Produces(MediaType.APPLICATION_JSON)
    public GitProjectCredentials getGitProject(@PathParam("id") Long id) {
        log.info("getGitProject with id: " + id);
        try {
            GitProject gitProject = labEvaluationService.getGitProject(id);
            if(gitProject == null) {
                gitProject = new GitProject();
            }
            return new GitProjectCredentials(gitProject.getGitProjectId(), gitProject.getDescription());

        } catch (LabEvaluationNotFoundException e) {
            log.warn(e.getMessage());
            return null;
        } catch (NoGitLabProjectConfiguredException e) {
            log.warn(e.getMessage());
            GitProject gitProject = new GitProject();
            return new GitProjectCredentials(gitProject.getGitProjectId(), gitProject.getDescription());
        }
    }

    @POST
    @Path("/{id}/gitProject")
    @Consumes(MediaType.APPLICATION_JSON)
    @Produces(MediaType.APPLICATION_JSON)
    public Boolean addGitProject(@PathParam("id") Long id, GitProjectCredentials gitProjectCredentials) {
        log.info("addGitProject with id: " + id + ", git project id: " + gitProjectCredentials.getId() + ", git project description: "+gitProjectCredentials.getDescription());
        try{
            labEvaluationService.addGitProject(id, gitProjectCredentials);
            return true;
        } catch (LabEvaluationNotFoundException e) {
            log.warn(e.getMessage());
            return false;
        }
    }

    @PUT
    @Path("/{id}/gitProject")
    @Consumes(MediaType.APPLICATION_JSON)
    @Produces(MediaType.APPLICATION_JSON)
    public Boolean updateGitProject(@PathParam("id") Long id, GitProjectCredentials gitProjectCredentials) {
        log.info("updateGitProject with id: " + id + ", git project id: " + gitProjectCredentials.getId() + ", git project description: "+gitProjectCredentials.getDescription());
        try {
            labEvaluationService.updateGitProject(id, gitProjectCredentials);
            return true;
        } catch (LabEvaluationNotFoundException e) {
            log.warn(e.getMessage());
            return false;
        }
    }

    @GET
    @Path("/{id}")
    @Produces(MediaType.APPLICATION_JSON)
    public LabEvaluationCredentials getLabData(@PathParam("id") Long id) {
        log.info("get lab evaluation data for id :"+id);
        try {
            LabEvaluation labEvaluation = labEvaluationService.findById(id);
            return new LabEvaluationCredentials(labEvaluation.getId(), labEvaluation.getName(), labEvaluation.getStartDate(), labEvaluation.getEndDate());
        } catch (LabEvaluationNotFoundException e) {
            log.warn(e.getMessage());
            return null;
        }
    }
}
