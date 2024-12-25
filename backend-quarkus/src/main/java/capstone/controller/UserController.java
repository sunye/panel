package capstone.controller;


import capstone.controller.credentials.UpdateRoleUserDTO;
import capstone.core.user.Teacher;
import capstone.core.user.UserRole;

import capstone.controller.credentials.TeachingUnitCredentials;
import capstone.controller.credentials.UserCredentials;
import capstone.core.teachingunit.TeachingUnit;

import capstone.core.user.Users;
import capstone.core.util.Constant;
import capstone.core.util.TokenResponse;
import capstone.data.service.UserRoleService;
import capstone.data.service.UsersService;
import capstone.data.service.exception.RoleNotFoundException;
import capstone.data.service.exception.TeachingUnitNotFoundException;
import capstone.data.service.exception.UserNotFoundException;
import capstone.data.service.exception.UsernameAlreadyExistsException;
import io.quarkus.mailer.Mail;
import io.quarkus.mailer.Mailer;
import jakarta.annotation.security.RolesAllowed;
import jakarta.inject.Inject;
import jakarta.ws.rs.*;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.h2.engine.User;
import org.jboss.resteasy.reactive.ResponseStatus;

import java.util.ArrayList;
import java.util.List;
import java.util.Collection;

import static capstone.data.service.impl.UserRoleServiceImpl.STUDENT_ROLE;
import static capstone.data.service.impl.UserRoleServiceImpl.TEACHER_ROLE;

@Path("/api/users")
@RequiredArgsConstructor
@Slf4j
public class UserController {

    @Inject
    private UsersService usersService;
    @Inject
    private UserRoleService userRoleService;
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
                    userCredentials = new UserCredentials(u.getUsername(), ((Teacher) u).getToken());
                }else{
                    userCredentials = new UserCredentials(u.getUsername());
                }

                userCredentials.setRoles(u.getRoles());
                String token = usersService.generateToken(u);
                return Response.ok().entity(new TokenResponse(token,"3600", userCredentials.getRoles(), userCredentials.getUsername(), userCredentials.getNumber())).build();
            } else {
                return Response.status(Response.Status.UNAUTHORIZED).build();
            }
        } catch (UserNotFoundException e) {
            return Response.status(Response.Status.NOT_FOUND).build();
        }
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
    public Response registersTeacher(UserCredentials user){
        UserRole role = userRoleService.findByRole(TEACHER_ROLE);
        if (role == null) {
            role = new UserRole(TEACHER_ROLE);
            userRoleService.saveRole(role);
        }
        log.info("register with username: "+user.getUsername());
        try{
            usersService.saveTeacher(user);
            List<UserRole> roles = new ArrayList<>();
            roles.add(role);
            usersService.updateUserRole(user.getUsername(), roles);

            return Response.status(Response.Status.CREATED).build();
        } catch(UsernameAlreadyExistsException e) {
            log.warn(e.getMessage());
            return Response.status(Response.Status.CONFLICT).build();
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
    public Response registersStudent(UserCredentials user){
        UserRole role = userRoleService.findByRole(STUDENT_ROLE);
        if (role == null) {
            role = new UserRole(STUDENT_ROLE);
            userRoleService.saveRole(role);
        }
        log.info("register with username: "+user.getUsername());
        try{
            usersService.saveStudent(user);
            List<UserRole> roles = new ArrayList<>();
            roles.add(role);
            usersService.updateUserRole(user.getUsername(), roles);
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
            return Response.ok(user).build();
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
            if (u == null) {
                return null;
            }
            List<UserRole> roles = new ArrayList<>();
            for (int i = 0; i < user.getRoles().size(); i++) {
                log.info("All roles: "+ userRoleService.findAll());
                log.info("find role: "+user.getRoles().get(i));
                UserRole role = userRoleService.findByRole(user.getRoles().get(i));
                log.info("role find: "+role);
                roles.add(role);
            }
            usersService.updateUserRole(u.getUsername(), roles);
            return Response.ok().build();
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
            //return true;
        } catch (UserNotFoundException e) {
            log.warn(e.getMessage());
            return Response.status(Response.Status.NOT_FOUND)
                    .entity("{\"details\":\"User\" }")
                    .build();
            //return false;
        } catch (TeachingUnitNotFoundException e) {
            log.warn(e.getMessage());
            return Response.status(Response.Status.NOT_FOUND)
                    .entity("{\"details\":\"TeachingUnit\" }")
                    .build();
            //return false;
        }
    }

    @POST
    @Path("/{username}/suppTeachingUnits/{code}")
    public boolean removeUserFromTeachingUnit(@PathParam("username") String username, @PathParam("code") String code) {
        log.info("removeUserFromTeachingUnit with username: "+username+ " and code :"+code);

        try {
            usersService.removeUserFromTeachingUnit(username, code);
            return true;
        } catch (UserNotFoundException | TeachingUnitNotFoundException e) {
            log.warn(e.getMessage());
            return false;
        }
    }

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

    //TODO: replace this method by 2, 1 for teachers, 1 for students
    @GET
    @Path("/")
    public Collection<UserCredentials> getUsers() {
        log.info("getUsers");
        Collection<Users> users = usersService.findAll();
        Collection<UserCredentials> usersCredentials = new ArrayList<>();
        for(Users u : users) {
            UserCredentials temp = new UserCredentials(u.getUsername(),"","","", u.getRoles());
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
            return Response.status(Response.Status.UNAUTHORIZED).build();
        }
    }

}
