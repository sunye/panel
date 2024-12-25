package capstone.controller;


import capstone.controller.credentials.LabEvaluationCredentials;
import capstone.controller.credentials.TeachingUnitCredentials;
import capstone.controller.credentials.UserCredentials;
import capstone.core.labevaluation.LabEvaluation;
import capstone.core.teachingunit.TeachingUnit;
import capstone.core.user.Student;
import capstone.core.user.Users;
import capstone.core.util.Constant;
import capstone.data.service.TeachingUnitService;
import capstone.data.service.exception.TeachingUnitAlreadyExistsException;
import capstone.data.service.exception.TeachingUnitNotFoundException;
import jakarta.inject.Inject;
import jakarta.ws.rs.*;
import jakarta.ws.rs.core.MediaType;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.jboss.resteasy.reactive.ResponseStatus;

import java.util.ArrayList;
import java.util.Collection;

@Path("/api")
@RequiredArgsConstructor
@Slf4j
public class TeachingUnitController {
    @Inject
    private TeachingUnitService teachingUnitService;

    @GET
    @Path("/teachingUnits")
    public Collection<TeachingUnitCredentials> getTeachingUnits() {
        log.info("getTeachingUnits");
        Collection<TeachingUnit> teachingUnits = teachingUnitService.findAll();
        Collection<TeachingUnitCredentials> teachingUnitCredentials = new ArrayList<>();
        for(TeachingUnit t : teachingUnits) {
            TeachingUnitCredentials temp = new TeachingUnitCredentials(t.getCode(),t.getName());
            teachingUnitCredentials.add(temp);
        }
        return teachingUnitCredentials;
    }

    @GET
    @Path("/teachingUnits/{code}")
    public TeachingUnitCredentials getTeachingUnit(@PathParam("code") String code){
        log.info("getTeachingUnit by code");
        TeachingUnit teachingUnit = teachingUnitService.findByCode(code);
        return new TeachingUnitCredentials(teachingUnit.getCode(), teachingUnit.getName());
    }

    // TODO: update Path : replace /createTeachingUnit with /teachingUnits
    @POST
    @Path("/teachingUnits/create")
    @Consumes(MediaType.APPLICATION_JSON)
    @Produces(MediaType.APPLICATION_JSON)
    @ResponseStatus(Constant.HTTP_CREATED)
    public boolean createTeachingUnit(TeachingUnitCredentials teachingUnitCredentials){
        log.info("createTeachingUnit with code: "+teachingUnitCredentials.getCode());
        try{
            teachingUnitService.saveTeachingUnit(teachingUnitCredentials);
            return true;
        }catch(TeachingUnitAlreadyExistsException e){
            log.warn(e.getMessage());
            return false;
        }
    }

    @GET
    @Path("/teachingUnits/{code}/users")
    public Collection<UserCredentials> getUsers(@PathParam("code") String code) {
        log.info("getUsers with code: "+code);
        Collection<Users> users = teachingUnitService.getUsers(code);
        Collection<UserCredentials> usersCredentials = new ArrayList<>();
        for(Users u : users) {
            // Only usernames are entered for security reasons
            // log.info("getUSers "+u.toString());
            UserCredentials temp;
            if(u instanceof Student){
                temp = new UserCredentials(u.getUsername(), ((Student) u).getNumber());
                // log.info("temp "+u.getUsername()+" "+((Student) u).getNumber());
            }else{
                temp = new UserCredentials(u.getUsername());
            }
            // log.info("tempAfter "+u.getUsername());

            usersCredentials.add(temp);
        }
        return usersCredentials;
    }

    @PUT
    @Path("/teachingUnits/{code}")
    @Produces(MediaType.APPLICATION_JSON)
    public boolean rename(@PathParam("code") String code, @QueryParam("newName") String newName) {
        log.info("rename with code: " + code + ", newName: " + newName);
        try {
            teachingUnitService.renameTeachingUnit(code,newName);
            return true;
        } catch (TeachingUnitNotFoundException e) {
            log.warn(e.getMessage());
            return false;
        }
    }

    @GET
    @Path("/teachingUnits/{code}/labEvaluations")
    public Collection<LabEvaluationCredentials> getAllLabEvaluations(@PathParam("code") String code) {
        log.info("getAllLabEvaluations with code: " + code);
        Collection<LabEvaluation> labEvaluations = teachingUnitService.findAllLabEvaluations(code);
        Collection<LabEvaluationCredentials> labEvaluationCredentials = new ArrayList<>();

        for(LabEvaluation le : labEvaluations) {
            LabEvaluationCredentials temp = new LabEvaluationCredentials();
            temp.setId(le.getId());
            temp.setName(le.getName());
            temp.setStartDate(le.getStartDate());
            temp.setEndDate(le.getEndDate());

            labEvaluationCredentials.add(temp);
        }
        return labEvaluationCredentials;
    }

    @POST
    @Path("/teachingUnits/{code}/labEvaluations")
    @Consumes(MediaType.APPLICATION_JSON)
    @Produces(MediaType.APPLICATION_JSON)
    public boolean addEvaluationToTeachingUnit(@PathParam("code") String code, LabEvaluationCredentials labEvaluationCredentials) {
        log.info("addEvaluationToTeachingUnit with code: " + code);
        try {
            teachingUnitService.addLabEvaluation(code, labEvaluationCredentials);
            return true;
        } catch (TeachingUnitNotFoundException e) {
            log.warn(e.getMessage());
            return false;
        }
    }

}
