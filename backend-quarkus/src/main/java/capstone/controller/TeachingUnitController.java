package capstone.controller;


import capstone.controller.credentials.LabEvaluationCredentials;
import capstone.controller.credentials.TeachingUnitCredentials;
import capstone.controller.credentials.UserCredentials;
import capstone.core.entity.labevaluation.LabEvaluation;
import capstone.core.entity.teachingunit.TeachingUnit;
import capstone.core.entity.user.Student;
import capstone.core.entity.user.Teacher;
import capstone.core.entity.user.Users;
import capstone.core.util.Constant;
import capstone.core.service.TeachingUnitService;
import capstone.core.service.exception.teachingunit.TeachingUnitAlreadyExistsException;
import capstone.core.service.exception.teachingunit.TeachingUnitNotFoundException;
import jakarta.inject.Inject;
import jakarta.ws.rs.*;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.jboss.resteasy.reactive.ResponseStatus;

import java.util.ArrayList;
import java.util.Collection;

/**
 * REST controller for managing teaching units.
 * Provides endpoints for retrieving, creating, updating, and managing users and evaluations within teaching units.
 */
@Path("/api/teachingUnits")
@RequiredArgsConstructor
@Slf4j
public class TeachingUnitController {
    @Inject
    private TeachingUnitService teachingUnitService;


    /**
     * Retrieves all teaching units.
     *
     * @return a {@link Response} containing a collection of {@link TeachingUnitCredentials}.
     */
    @GET
    @Path("/")
    public Response getTeachingUnits() {
        log.info("getTeachingUnits");
        Collection<TeachingUnit> teachingUnits = teachingUnitService.findAll();
        Collection<TeachingUnitCredentials> teachingUnitCredentials = new ArrayList<>();
        for(TeachingUnit t : teachingUnits) {
            TeachingUnitCredentials temp = new TeachingUnitCredentials(t.getCode(),t.getName());
            teachingUnitCredentials.add(temp);
        }
        return Response.ok(teachingUnitCredentials).build();
    }


    /**
     * Retrieves a specific teaching unit by its code.
     *
     * @param code the unique identifier of the teaching unit.
     * @return a {@link Response} containing the {@link TeachingUnitCredentials} of the requested teaching unit.
     *         Returns 404 status if the teaching unit is not found.
     */
    @GET
    @Path("/{code}")
    public Response getTeachingUnit(@PathParam("code") String code){
        log.info("getTeachingUnit by code");

        try {
            TeachingUnit teachingUnit = teachingUnitService.findByCode(code);
            TeachingUnitCredentials teachingUnitCredentials = new TeachingUnitCredentials(teachingUnit.getCode(), teachingUnit.getName());
            return Response.ok(teachingUnitCredentials).build();
        } catch (TeachingUnitNotFoundException e) {
            log.warn(e.getMessage());
            return Response.status(Response.Status.NOT_FOUND).build();
        }
    }


    /**
     * Creates a new teaching unit.
     *
     * @param teachingUnitCredentials the credentials of the teaching unit to create.
     * @return a {@link Response} with a 200 status on success.
     *         Returns 409 status if the teaching unit already exists.
     */
    @POST
    @Path("/create")
    @Consumes(MediaType.APPLICATION_JSON)
    @Produces(MediaType.APPLICATION_JSON)
    @ResponseStatus(Constant.HTTP_CREATED)
    public Response createTeachingUnit(TeachingUnitCredentials teachingUnitCredentials){
        log.info("createTeachingUnit with code: "+teachingUnitCredentials.getCode());
        try{
            teachingUnitService.saveTeachingUnit(teachingUnitCredentials);
            return Response.ok().build();
        }catch(TeachingUnitAlreadyExistsException e){
            log.warn(e.getMessage());
            return Response.status(Response.Status.CONFLICT).build();
        }
    }

    /**
     * Retrieves users associated with a teaching unit.
     *
     * @param code the unique identifier of the teaching unit.
     * @return a {@link Response} containing a collection of {@link UserCredentials}
     * where the 'token' field is null for students, the 'number' field is null for teachers and the 'password' and 'roles' fields are null for both.
     *         Returns 404 status if the teaching unit is not found.
     */
    @GET
    @Path("/{code}/users")
    public Response getUsers(@PathParam("code") String code) {
        log.info("getUsers with code: "+code);
        try {
            Collection<Users> users = teachingUnitService.getUsers(code);
            Collection<UserCredentials> usersCredentials = new ArrayList<>();
            for(Users u : users) {
                // Only usernames, firstname and lastname (and number for students) are entered for security reasons
                UserCredentials temp;
                temp = new UserCredentials();
                temp.setUsername(u.getUsername());
                temp.setFirstname(u.getFirstname());
                temp.setLastname(u.getLastname());
                if(u instanceof Student student){
                    temp.setNumber(student.getNumber());
                }
                if (u instanceof Teacher teacher)
                    temp.setToken(teacher.getToken());

                usersCredentials.add(temp);
            }
            return Response.ok(usersCredentials).build();
        } catch (TeachingUnitNotFoundException e) {
            log.warn(e.getMessage());
            return Response.status(Response.Status.NOT_FOUND).build();
        }

    }

    /**
     * Renames a teaching unit.
     *
     * @param code    the unique identifier of the teaching unit to rename.
     * @param newName the new name for the teaching unit.
     * @return a {@link Response} with a 200 status on success.
     *         Returns 404 status if the teaching unit is not found.
     */
    @PUT
    @Path("/{code}")
    @Produces(MediaType.APPLICATION_JSON)
    public Response rename(@PathParam("code") String code, @QueryParam("newName") String newName) {
        log.info("rename with code: " + code + ", newName: " + newName);
        try {
            teachingUnitService.renameTeachingUnit(code,newName);
            return Response.ok(true).build();
        } catch (TeachingUnitNotFoundException e) {
            log.warn(e.getMessage());
            return Response.status(Response.Status.NOT_FOUND).build();
        }
    }

    /**
     * Retrieves all lab evaluations associated with a teaching unit.
     *
     * @param code the unique identifier of the teaching unit.
     * @return a {@link Response} containing a collection of {@link LabEvaluationCredentials}.
     *         Returns 404 status if the teaching unit is not found.
     */
    @GET
    @Path("/{code}/labEvaluations")
    public Response getAllLabEvaluations(@PathParam("code") String code) {
        log.info("getAllLabEvaluations with code: " + code);
        try {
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
            return Response.ok(labEvaluationCredentials).build();
        } catch (TeachingUnitNotFoundException e) {
            log.warn(e.getMessage());
            return Response.status(Response.Status.NOT_FOUND).build();
        }

    }

    /**
     * Adds a new lab evaluation to a teaching unit.
     *
     * @param code                  the unique identifier of the teaching unit.
     * @param labEvaluationCredentials the credentials of the lab evaluation to add.
     * @return a {@link Response} with a 200 status on success.
     *         Returns 404 status if the teaching unit is not found.
     */
    @POST
    @Path("/{code}/labEvaluations")
    @Consumes(MediaType.APPLICATION_JSON)
    @Produces(MediaType.APPLICATION_JSON)
    public Response addEvaluationToTeachingUnit(@PathParam("code") String code, LabEvaluationCredentials labEvaluationCredentials) {
        log.info("addEvaluationToTeachingUnit with code: " + code);
        try {
            teachingUnitService.addLabEvaluation(code, labEvaluationCredentials);
            return Response.ok().build();
        } catch (TeachingUnitNotFoundException e) {
            log.warn(e.getMessage());
            return Response.status(Response.Status.NOT_FOUND).build();
        }
    }

    /**
     * Retrieves the teacher associated with a given teaching unit code, including their token.
     *
     * @param code the unique code of the teaching unit
     * @return a {@link Response} containing:
     *         - The teacher's credentials in JSON format if found ({@link UserCredentials}).
     *         - A 404 Not Found status with a JSON entity `{"details":"TeachingUnit"}` if the teaching unit is not found.
     *         - A 404 Not Found status with a JSON entity `{"details":"Teacher"}` if no teacher is associated with the teaching unit.
     */
    @GET
    @Path("/getTeacherWithToken/{code}")
    @Consumes(MediaType.APPLICATION_JSON)
    @Produces(MediaType.APPLICATION_JSON)
    public Response getTeacherWithToken(@PathParam("code") String code) {
        log.info("getTeacherWithToken with code: " + code);
        try {
            Collection<Users> users = teachingUnitService.getUsers(code);
            for(Users u : users) {
                if(u instanceof Teacher teacher) {
                    return Response.ok(new UserCredentials(teacher.getUsername(),teacher.getFirstname(),teacher.getLastname(),null, teacher.getToken(),null,null)).build();
                }
            }
        } catch (TeachingUnitNotFoundException e) {
            log.warn(e.getMessage());
            return Response.status(Response.Status.NOT_FOUND)
                    .entity("{\"details\":\"TeachingUnit\" }")
                    .build();
        }
        return Response.status(Response.Status.NOT_FOUND)
                .entity("{\"details\":\"Teacher\" }")
                .build();
    }
}
