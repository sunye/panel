package capstone.controller;

import capstone.controller.credentials.TeachingUnitCredentials;
import capstone.controller.credentials.UserCredentials;
import capstone.core.teachingunit.TeachingUnit;
import capstone.core.user.Users;
import capstone.core.util.Constant;
import capstone.data.service.UsersService;
import jakarta.inject.Inject;
import jakarta.ws.rs.*;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.jboss.resteasy.reactive.ResponseStatus;

import java.util.ArrayList;
import java.util.Collection;

@Path("/api")
@RequiredArgsConstructor
@Slf4j
public class UserController {

    @Inject
    private UsersService usersService;

    @POST
    @Path("/login")
    @Consumes(MediaType.APPLICATION_JSON)
    @Produces(MediaType.APPLICATION_JSON)
    public Response login(UserCredentials user) {
        log.info("login with username: "+user.getUsername());
        if (Boolean.TRUE.equals(usersService.isInRepository(user.getUsername(), user.getPassword()))) {
            Users u = usersService.findByUsername(user.getUsername());
            return Response.ok(u).build();
        }
        return Response.status(Response.Status.UNAUTHORIZED).build();
    }

    /**
     * Create an account for a user given
     * @param user teacher who want to create an account
     * @return true if the teacher has been stored, false otherwise
     */
    @POST
    @Path("/registersTeacher")
    @Consumes(MediaType.APPLICATION_JSON)
    @Produces(MediaType.APPLICATION_JSON)
    @ResponseStatus(Constant.HTTP_CREATED)
    public boolean registersTeacher(/*@RestPath("user")*/ UserCredentials user){
        log.info("register with username: "+user.getUsername());
        try{
            Users userSaved = usersService.saveTeacher(user);
            return userSaved!=null;
        }catch(Exception e){
            log.warn(e.getMessage());
            return false;
        }
    }

    /**
     * Create an account for a user given
     * @param user student who want to create an account
     * @return true if the student has been stored, false otherwise
     */
    @POST
    @Path("/registersStudent")
    @Consumes(MediaType.APPLICATION_JSON)
    @Produces(MediaType.APPLICATION_JSON)
    @ResponseStatus(Constant.HTTP_CREATED)
    public boolean registersStudent(/*@RestPath("user")*/ UserCredentials user){
        log.info("register with username: "+user.getUsername());
        try{
            Users userSaved = usersService.saveStudent(user);
            return userSaved!=null;
        }catch(Exception e){
            log.warn(e.getMessage());
            return false;
        }
    }


    /**
     * Change a user password with a new value
     * @param user user to change password
     * @return true if the password has been changed, false otherwise
     */
    @PUT
    @Path("/newPassword")
    @Consumes(MediaType.APPLICATION_JSON)
    @Produces(MediaType.APPLICATION_JSON)
    public boolean newPassword(/*@RestPath("user")*/ UserCredentials user){
        log.info("changePassword with username: "+user.getUsername());
        return usersService.changePassword(user.getUsername(), user.getPassword());
    }

    /**
     * Retrieve a user for a certain username
     * @param username username of the user retrieved
     * @return A user
     */
    @GET
    @Path("/user/{username}")
    @Consumes(MediaType.APPLICATION_JSON)
    @Produces(MediaType.APPLICATION_JSON)
    public Users getUser(/*@RestPath("username")*/ String username){
        log.info("get user for username: "+username);
        return usersService.findByUsername(username);
    }

    @POST
    @Path("users/{username}/teachingUnits/{code}")
    public boolean addUserToTeachingUnit(@PathParam("username") String username, @PathParam("code") String code) {
        log.info("addUserToTeachingUnit with username: "+username+ " and code :"+" code");
        return usersService.addUserToTeachingUnit(username, code);
    }

    @GET
    @Path("users/{username}/teachingUnits")
    public Collection<TeachingUnitCredentials> getTeachingUnits(@PathParam("username") String username) {
        log.info("getTeachingUnits with username: "+username);
        usersService.addUserToTeachingUnit(username, "X22720");
        Collection<TeachingUnit> teachingUnits = usersService.getTeachingUnits(username);
        Collection<TeachingUnitCredentials> teachingUnitCredentials = new ArrayList<>();
        for(TeachingUnit t : teachingUnits) {
            TeachingUnitCredentials temp = new TeachingUnitCredentials(t.getCode(),t.getName());
            teachingUnitCredentials.add(temp);
        }
        return teachingUnitCredentials;
    }

}
