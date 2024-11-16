package capstone.controller;


import jakarta.ws.rs.Consumes;
import jakarta.ws.rs.POST;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;
import org.jboss.resteasy.reactive.RestForm;
import org.jboss.resteasy.reactive.multipart.FileUpload;

import java.util.HashMap;
import java.util.Map;

@Path("/uploads")
public class UploadController {

    @Path("/track-progress")
    @POST
    @Consumes(MediaType.MULTIPART_FORM_DATA)
    public Response uploadFile(@RestForm("file") FileUpload file) {

        // Préparation de la réponse JSON
        Map<String, String> responseMap = new HashMap<>();
        responseMap.put("message", "Fichier reçu");
        responseMap.put("status", "Upload en cours");

        // On retourne une réponse immédiate pour indiquer que l'upload est en cours (pour pouvoir suivre sa progression).
        return Response.ok(responseMap).build();
    }
}
