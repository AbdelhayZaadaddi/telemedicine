package com.auto.telemedicine.resource;

import com.auto.telemedicine.service.rendezvous.CreneauPrisException;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;
import jakarta.ws.rs.ext.ExceptionMapper;
import jakarta.ws.rs.ext.Provider;
import java.util.Map;

// Slot taken meanwhile: answer 409 Conflict {"erreur": "..."}
@Provider
public class CreneauPrisMapper implements ExceptionMapper<CreneauPrisException> {

    @Override
    public Response toResponse(CreneauPrisException e) {
        return Response.status(Response.Status.CONFLICT)
                .type(MediaType.APPLICATION_JSON)
                .entity(Map.of("erreur", e.getMessage()))
                .build();
    }
}
