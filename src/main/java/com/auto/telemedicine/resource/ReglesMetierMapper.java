package com.auto.telemedicine.resource;

import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;
import jakarta.ws.rs.ext.ExceptionMapper;
import jakarta.ws.rs.ext.Provider;

import java.util.Map;

// When a service throws IllegalArgumentException in the API (a business rule is broken,
// e.g. "end before start"), answer 400 {"erreur": "..."}
@Provider
public class ReglesMetierMapper implements ExceptionMapper<IllegalArgumentException> {

    @Override
    public Response toResponse(IllegalArgumentException e) {
        return Response.status(Response.Status.BAD_REQUEST)
                .type(MediaType.APPLICATION_JSON)
                .entity(Map.of("erreur", e.getMessage()))
                .build();
    }
}
