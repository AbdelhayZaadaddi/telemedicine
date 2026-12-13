package com.auto.telemedicine.resource;

import com.auto.telemedicine.security.AccesRefuseException;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;
import jakarta.ws.rs.ext.ExceptionMapper;
import jakarta.ws.rs.ext.Provider;

import java.util.Map;

// When a service throws AccesRefuseException in the API, answer 403 {"erreur": "..."}
@Provider
public class AccesRefuseMapper implements ExceptionMapper<AccesRefuseException> {

    @Override
    public Response toResponse(AccesRefuseException e) {
        return Response.status(Response.Status.FORBIDDEN)
                .type(MediaType.APPLICATION_JSON)
                .entity(Map.of("erreur", e.getMessage()))
                .build();
    }
}
