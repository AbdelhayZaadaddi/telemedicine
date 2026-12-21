package com.auto.telemedicine.resource;

import com.auto.telemedicine.entity.RendezVous;
import com.auto.telemedicine.service.rendezvous.RendezVousService;
import jakarta.enterprise.context.RequestScoped;
import jakarta.inject.Inject;
import jakarta.ws.rs.Consumes;
import jakarta.ws.rs.POST;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.Produces;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;
import java.time.LocalDateTime;

// Appointments of the logged-in patient (reserved to PATIENT in web.xml).
//   POST /api/rendez-vous  {"medecinId":1,"dateHeure":"2026-12-21T09:00","motif":"Toux"}  -> 201
// Errors: 400 (rule broken), 409 (slot taken meanwhile)
@Path("/rendez-vous")
@RequestScoped
@Produces(MediaType.APPLICATION_JSON)
@Consumes(MediaType.APPLICATION_JSON)
public class RendezVousResource {

    // What the patient sends
    public record Demande(Long medecinId, LocalDateTime dateHeure, String motif) {
    }

    @Inject
    private RendezVousService rendezVousService;

    @POST
    public Response reserver(Demande demande) {
        RendezVous r = rendezVousService.reserver(demande.medecinId(), demande.dateHeure(), demande.motif());
        return Response.status(Response.Status.CREATED).entity(RendezVousDTO.from(r)).build();
    }
}
