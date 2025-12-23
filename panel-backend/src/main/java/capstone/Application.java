package capstone;

import capstone.core.entity.user.Teacher;
import capstone.core.entity.user.Users;
import jakarta.ws.rs.GET;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.Produces;
import jakarta.ws.rs.core.MediaType;

@Path("/hello")
public class Application {
    @GET
    @Produces(MediaType.TEXT_PLAIN)
    public String hello() {
        return "Hello from Quarkus REST";
    }

    @Path("/test")
    @GET
    public Users user(){
        return new Teacher("username","firstname", "lastname", "password","token");
    }
}
