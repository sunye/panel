package capstone.controller;

import capstone.controller.credentials.GitProjectCredentials;
import capstone.controller.credentials.LabEvaluationCredentials;
import capstone.core.labevaluation.GitProject;
import capstone.core.labevaluation.LabEvaluation;
import capstone.data.service.LabEvaluationService;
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
        return labEvaluationService.renameLabEvaluation(id, newName);
    }
    @PUT
    @Path("/{id}/startDate")
    @Produces(MediaType.APPLICATION_JSON)
    public boolean updateStartDate(@PathParam("id") Long id, @QueryParam("newStartDate") String newStartDate) {
        log.info("updateStartDate with id: " + id + ", newStartDate: " + newStartDate);
        return labEvaluationService.updateLabEvaluationStartDate(id, Date.valueOf(newStartDate));
    }

    @PUT
    @Path("/{id}/endDate")
    @Produces(MediaType.APPLICATION_JSON)
    public boolean updateEndDate(@PathParam("id") Long id, @QueryParam("newEndDate") String newEndDate) {
        log.info("updateEndDate with id: " + id + ", newEndDate: " + newEndDate);
        return labEvaluationService.updateLabEvaluationEndDate(id, Date.valueOf(newEndDate));
    }

    @GET
    @Path("/{id}/gitProject")
    @Produces(MediaType.APPLICATION_JSON)
    public GitProjectCredentials getGitProject(@PathParam("id") Long id) {
        GitProject gitProject = labEvaluationService.getGitProject(id);
        return new GitProjectCredentials(gitProject.getGitProjectId(), gitProject.getDescription());
    }

    @POST
    @Path("/{id}/gitProject")
    @Consumes(MediaType.APPLICATION_JSON)
    @Produces(MediaType.APPLICATION_JSON)
    public Boolean addGitProject(@PathParam("id") Long id, GitProjectCredentials gitProjectCredentials) {
        log.info("addGitProject with id: " + id + ", git project id: " + gitProjectCredentials.getId() + ", git project description: "+gitProjectCredentials.getDescription());
        return labEvaluationService.addGitProject(id, gitProjectCredentials);
    }

    @PUT
    @Path("/{id}/gitProject")
    @Consumes(MediaType.APPLICATION_JSON)
    @Produces(MediaType.APPLICATION_JSON)
    public Boolean updateGitProject(@PathParam("id") Long id, GitProjectCredentials gitProjectCredentials) {
        log.info("updateGitProject with id: " + id + ", git project id: " + gitProjectCredentials.getId() + ", git project description: "+gitProjectCredentials.getDescription());
        return labEvaluationService.updateGitProject(id, gitProjectCredentials);
    }

    @GET
    @Path("/{id}")
    @Produces(MediaType.APPLICATION_JSON)
    public LabEvaluationCredentials getLabData(@PathParam("id") Long id) {
        log.info("get lab evaluation data for id :"+id);
        LabEvaluation labEvaluation = labEvaluationService.findById(id);
        return new LabEvaluationCredentials(labEvaluation.getId(), labEvaluation.getName(), labEvaluation.getStartDate(), labEvaluation.getEndDate());
    }
}
