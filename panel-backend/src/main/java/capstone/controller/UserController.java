package capstone.controller;


import capstone.controller.credentials.UpdateRoleUserDTO;
import capstone.core.entity.user.Teacher;
import capstone.core.entity.user.UserRole;

import capstone.controller.credentials.TeachingUnitCredentials;
import capstone.controller.credentials.UserCredentials;
import capstone.core.entity.teachingunit.TeachingUnit;

import capstone.core.entity.user.Users;
import capstone.core.util.Constant;
import capstone.core.util.TokenResponse;
import capstone.core.service.UserRoleService;
import capstone.core.service.UsersService;
import capstone.core.service.exception.RoleNotFoundException;
import capstone.core.service.exception.teachingunit.TeachingUnitNotFoundException;
import capstone.core.service.exception.user.UserNotFoundException;
import capstone.core.service.exception.user.UsernameAlreadyExistsException;
import io.quarkus.mailer.Mail;
import io.quarkus.mailer.Mailer;
import jakarta.annotation.security.RolesAllowed;
import jakarta.inject.Inject;
import jakarta.transaction.Transactional;
import jakarta.ws.rs.*;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.jboss.resteasy.reactive.ResponseStatus;

import java.util.HashMap;
import java.util.Map;

import java.util.ArrayList;
import java.util.List;
import java.util.Collection;

import static capstone.core.service.impl.UserRoleServiceImpl.STUDENT_ROLE;

@Path("/api/users")
@RequiredArgsConstructor
@Slf4j
public class UserController {

    @Inject
    UsersService usersService;
    @Inject
    UserRoleService userRoleService;
    @Inject
    Mailer mailer;

    @POST
    @Path("/login")
    @Consumes(MediaType.APPLICATION_JSON)
    @Produces(MediaType.APPLICATION_JSON)
    public Response login(UserCredentials user) throws Exception {
        log.info("login with username: "+user.getUsername());
        UserRole roleStudent = new UserRole(STUDENT_ROLE);
        userRoleService.saveRole(roleStudent);

        try {
            Boolean check = usersService.checkPassword(user.getUsername(), user.getPassword());
            if (Boolean.TRUE.equals(check)) {
                Users u = usersService.findByUsername(user.getUsername());
                UserCredentials userCredentials;
                if(u instanceof Teacher){
                    userCredentials = new UserCredentials(u.getUsername(), ((Teacher) u).getGitlabToken());
                }else{
                    userCredentials = new UserCredentials(u.getUsername());
                }

                userCredentials.setRoles(u.getRoles());
                String jwtToken = usersService.generateJwtToken(u);
                return Response.ok().entity(new TokenResponse(jwtToken,"3600", userCredentials.getRoles(), userCredentials.getUsername(), userCredentials.getNumber())).build();
            } else {
                return Response.status(Response.Status.UNAUTHORIZED).build();
            }
        } catch (UserNotFoundException e) {
            return Response.status(Response.Status.NOT_FOUND).build();
        }
    }

    /**
     * Create an account for a given teacher
     * @param user, credentials of a teacher who want to create an account
     * @return Response.Status.CREATED if the teacher has been stored, Response.Status.CONFLICT otherwise
     * (the username of the teacher is already used)
     */
    @POST
    @Path("/registersTeacher")
    @Consumes(MediaType.APPLICATION_JSON)
    @Produces(MediaType.APPLICATION_JSON)
    @ResponseStatus(Constant.HTTP_CREATED)
    public Response registersTeacher(UserCredentials user){
        log.info("register with username: "+user.getUsername());
        try{
            usersService.saveTeacher(user);
            return Response.status(Response.Status.CREATED).build();
        } catch(UsernameAlreadyExistsException e) {
            log.warn(e.getMessage());
            return Response.status(Response.Status.CONFLICT).build();
        }
    }

    /**
     * Create an account for a user given
     * @param user, credentials of a student who want to create an account
     * @return Response.Status.CREATED if the student has been stored, Response.Status.CONFLICT otherwise
     * (the username of the teacher is already used)
     */
    @POST
    @Path("/registersStudent")
    @Consumes(MediaType.APPLICATION_JSON)
    @Produces(MediaType.APPLICATION_JSON)
    @ResponseStatus(Constant.HTTP_CREATED)
    public Response registersStudent(UserCredentials user){
        log.info("register with username: "+user.getUsername());
        try{
            usersService.saveStudent(user);
            return Response.status(Response.Status.CREATED).build();
        //TODO: Return status code
        }catch(Exception e){
            log.warn(e.getMessage());
            return Response.status(Response.Status.INTERNAL_SERVER_ERROR).build();
        }
    }


    /**
     * Change a user password with a new value
     * @param user user to change password
     * @return true if the password has been changed, false otherwise
     */
    @PUT
    @Path("/newPassword")
    @Transactional
    @Consumes(MediaType.APPLICATION_JSON)
    @Produces(MediaType.APPLICATION_JSON)
    public Response newPassword(/*@RestPath("user")*/ UserCredentials user){
        log.info("changePassword with username: "+user.getUsername());
        try {
            usersService.changePassword(user.getUsername(), user.getPassword());
            return Response.status(Response.Status.OK).build();
        } catch (UserNotFoundException e) {
            log.warn(e.getMessage());
            return Response.status(Response.Status.NOT_FOUND).build();
        }
    }

    /**
     * Retrieve a user for a certain username
     * @param username username of the user retrieved
     * @return A user
     */
    @GET
    @Path("/{username}")
    @Consumes(MediaType.APPLICATION_JSON)
    @Produces(MediaType.APPLICATION_JSON)
    public Response getUser(String username){
        log.info("get user for username: " + username);
        try {
            Users user = usersService.findByUsername(username);
            return Response.ok(new UserCredentials(user.getUsername(), user.getRoles())).build();
        } catch (UserNotFoundException e) {
            log.warn(e.getMessage());
            return Response.status(Response.Status.NOT_FOUND)
                    .build();
        }
    }

    //TODO : POST ==> PUT
    @POST
    @Path("/updateUserRole")
    @Consumes(MediaType.APPLICATION_JSON)
    @Produces(MediaType.APPLICATION_JSON)
    @RolesAllowed({"ADMIN"})
    public Response updateUserRole(/*@RestPath("user")*/ UpdateRoleUserDTO user) {
        log.info("updateUserRole with username: "+user.getUsername());
        log.info("updateUserRole with roles: "+user.getRoles());

        try {
            Users u = usersService.findByUsername(user.getUsername());
            List<UserRole> roles = new ArrayList<>();
            for (int i = 0; i < user.getRoles().size(); i++) {
                log.info("All roles: "+ userRoleService.findAll());
                log.info("find role: "+user.getRoles().get(i));
                UserRole role = userRoleService.findByRole(user.getRoles().get(i));
                log.info("role find: "+role);
                roles.add(role);
            }
            usersService.updateUserRole(u.getUsername(), roles);
            return Response.ok(new UserCredentials(u.getUsername(), u.getRoles())).build();
        } catch (UserNotFoundException e) {
            log.warn(e.getMessage());
            return Response.status(Response.Status.NOT_FOUND)
                    .entity("{\"details\":\"User\" }")
                    .build();
        } catch (RoleNotFoundException e) {
            log.warn(e.getMessage());
            return Response.status(Response.Status.NOT_FOUND)
                    .entity("{\"details\":\"Role\" }")
                    .build();
        }
    }

    @POST
    @Path("/{username}/teachingUnits/{code}")
    public Response addUserToTeachingUnit(@PathParam("username") String username, @PathParam("code") String code) {
        log.info("addUserToTeachingUnit with username: "+username+ " and code :"+code);

        try {
            usersService.addUserToTeachingUnit(username, code);
            return Response.ok().build();
        } catch (UserNotFoundException e) {
            log.warn(e.getMessage());
            return Response.status(Response.Status.NOT_FOUND)
                    .entity("{\"details\":\"User\" }")
                    .build();
        } catch (TeachingUnitNotFoundException e) {
            log.warn(e.getMessage());
            return Response.status(Response.Status.NOT_FOUND)
                    .entity("{\"details\":\"TeachingUnit\" }")
                    .build();
        }
    }

    @POST
    @Path("/{username}/suppTeachingUnits/{code}")
    public Response removeUserFromTeachingUnit(@PathParam("username") String username, @PathParam("code") String code) {
        log.info("removeUserFromTeachingUnit with username: "+username+ " and code :"+code);

        try {
            usersService.removeUserFromTeachingUnit(username, code);
            return Response.ok().build();
        } catch (UserNotFoundException e) {
            log.warn(e.getMessage());
            return Response.status(Response.Status.NOT_FOUND)
                    .entity("{\"details\":\"User\" }")
                    .build();
        } catch (TeachingUnitNotFoundException e) {
            log.warn(e.getMessage());
            return Response.status(Response.Status.NOT_FOUND)
                    .entity("{\"details\":\"TeachingUnit\" }")
                    .build();
        }
    }

    //TODO: send RESPONSE
    @GET
    @Path("/{username}/teachingUnits")
    public Collection<TeachingUnitCredentials> getTeachingUnits(@PathParam("username") String username) {
        log.info("getTeachingUnits with username: "+username);

        try {
            Collection<TeachingUnit> teachingUnits = usersService.getTeachingUnits(username);
            Collection<TeachingUnitCredentials> teachingUnitCredentials = new ArrayList<>();
            for(TeachingUnit t : teachingUnits) {
                TeachingUnitCredentials temp = new TeachingUnitCredentials(t.getCode(),t.getName());
                teachingUnitCredentials.add(temp);
            }
            return teachingUnitCredentials;
        } catch (UserNotFoundException e) {
            log.warn(e.getMessage());
            //TODO: Send error status code
            return new ArrayList<>();
        }
    }

    @POST
    @Path("/registersStudentsWithTeachingUnit")
    @Consumes(MediaType.APPLICATION_JSON)
    @Produces(MediaType.APPLICATION_JSON)
    public Response createStudentsWithTeachingUnit( @QueryParam("code") String code, Collection<UserCredentials> usersCredentials) {
        log.info("createStudentsWithTeachingUnit with Teaching Unit code: "+code);
        try{
            usersService.saveStudentsWithTeachingUnit(usersCredentials, code);
            return Response.ok().build();
            //return true;
        } catch (TeachingUnitNotFoundException e) {
            log.warn(e.getMessage());
            return Response.status(Response.Status.NOT_FOUND).build();
            //return false;
        }
    }

    //TODO: replace this method by 2, 1 for teachers, 1 for students (ou bien la garder et rajouter les 2)
    @GET
    @Path("/")
    public Collection<UserCredentials> getUsers() {
        log.info("getUsers");
        Collection<Users> users = usersService.findAll();
        Collection<UserCredentials> usersCredentials = new ArrayList<>();
        if (users == null) {
            return null;
        }
        for(Users u : users) {
            UserCredentials temp = new UserCredentials(u.getUsername(),"","","","","", u.getRoles());
            usersCredentials.add(temp);
        }
        return usersCredentials;
    }

    //TODO: update path in front (/api/sendMail ==> /api/users/sendMail)
    @GET
    @Path("/sendMail")
    @Produces(MediaType.APPLICATION_JSON)
    @RolesAllowed({"ADMIN"})
    public Response sendEmail(){
        Mail mail = Mail.withText("mohamed-abdallah.cherif@etu.univ-nantes.fr","Test", "Hello");
        mailer.send(mail);
        return Response.ok("Bien envoyé").build();
    }

    //TODO: update path in front
    @PUT
    @Path("/updateToken")
    @Consumes(MediaType.APPLICATION_JSON)
    @Produces(MediaType.APPLICATION_JSON)
    @RolesAllowed({"ADMIN", "TEACHER"})
    public Response updateToken(UserCredentials user) {
        log.info("updateToken with username: "+user.getUsername());
        log.info("updateToken with token: "+user.getToken());

        try {
            usersService.changeToken(user.getUsername(), user.getToken());
            return Response.ok().build();
        } catch (UserNotFoundException e) {
            log.warn(e.getMessage());
            return Response.status(Response.Status.NOT_FOUND).build();
        }
    }

    /**
     * Update GitLab token for a user
     */
    @PUT
    @Path("/{username}/gitlab-token")
    @Consumes(MediaType.APPLICATION_JSON)
    @Produces(MediaType.APPLICATION_JSON)
    @RolesAllowed({"ADMIN", "TEACHER"})
    public Response updateGitLabToken(@PathParam("username") String username, Map<String, String> payload) {
        log.info("updateGitLabToken for username: " + username);
        
        String gitlabToken = payload.get("gitlabToken");
        String gitlabUsername = payload.get("gitlabUsername");
        
        try {
            usersService.updateGitLabToken(username, gitlabToken, gitlabUsername);
            return Response.ok().entity("{\"message\":\"GitLab token updated successfully\"}").build();
        } catch (UserNotFoundException e) {
            log.warn(e.getMessage());
            return Response.status(Response.Status.NOT_FOUND)
                    .entity("{\"error\":\"User not found\"}")
                    .build();
        } catch (Exception e) {
            log.error("Error updating GitLab token", e);
            return Response.status(Response.Status.INTERNAL_SERVER_ERROR)
                    .entity("{\"error\":\"Failed to update GitLab token\"}")
                    .build();
        }
    }

    /**
     * Get GitLab configuration for a user
     */
    @GET
    @Path("/{username}/gitlab-config")
    @Produces(MediaType.APPLICATION_JSON)
    @RolesAllowed({"ADMIN", "TEACHER"})
    public Response getGitLabConfig(@PathParam("username") String username) {
        log.info("getGitLabConfig for username: " + username);
        
        try {
            Users user = usersService.findUserByUsername(username);
            Map<String, String> config = new HashMap<>();
            config.put("gitlabUsername", user.getGitlabUsername());
            config.put("hasToken", user.getGitlabToken() != null && !user.getGitlabToken().isEmpty() ? "true" : "false");
            return Response.ok(config).build();
        } catch (UserNotFoundException e) {
            log.warn(e.getMessage());
            return Response.status(Response.Status.NOT_FOUND).build();
        }
    }

}
