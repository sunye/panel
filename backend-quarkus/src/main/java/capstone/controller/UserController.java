package capstone.controller;

import capstone.core.user.Users;
import capstone.data.service.UsersService;
import jakarta.ws.rs.Consumes;
import jakarta.ws.rs.POST;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.Produces;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;

@Path("/userAccount")
@RequiredArgsConstructor
@Slf4j
public class UserController {

    @Autowired
    private final UsersService usersService;

    @POST
    @Path("/login")
    @Consumes(MediaType.APPLICATION_JSON)
    @Produces(MediaType.APPLICATION_JSON)
    public Response login(Users user) {
        if (Boolean.TRUE.equals(usersService.isInRepository(user))) {
            user = usersService.findByUserName(user.getUsername());
            return Response.ok(user).build();
        }
        return Response.status(Response.Status.UNAUTHORIZED).build();
    }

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

}
