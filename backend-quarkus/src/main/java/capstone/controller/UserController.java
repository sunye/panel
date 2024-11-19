package capstone.controller;

import capstone.core.user.Teacher;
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
    /*
    @POST
    @Path("/register")
    @Consumes(MediaType.APPLICATION_JSON)
    @Produces(MediaType.APPLICATION_JSON)
    public Response register(Users user) {
        if(user.getUsername() == null || user.getPassword() == null){
            user.setUsername("admin");
            user.setPassword("admin");
        }
        if (Boolean.TRUE.equals(usersService.isInRepository(user))) {
            return Response.status(Response.Status.CONFLICT).build();
        }
        Users userSaved = usersService.saveUser(user);
        if (userSaved != null) {
            return Response.ok(userSaved).build();
        }
        return Response.status(Response.Status.CONFLICT).build();
    }
    */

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
        log.info("newPassword for user: "+user.getUsername());
        if(resetPassword(user.getUsername())){
            log.info("changePassword with username : "+user.getUsername());
            return usersService.changePassword(user.getUsername(), user.getPassword());
        }
        return false;
    }

    /**
     * @see UserController#newPassword(Users) newPassword
     */
    public boolean resetPassword(String username) {
        log.info("resetPassword with username: "+username);
        return usersService.resetPassword(username);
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

}
