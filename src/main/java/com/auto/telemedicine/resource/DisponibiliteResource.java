package com.auto.telemedicine.resource;

import com.auto.telemedicine.entity.Disponibilite;
import com.auto.telemedicine.service.rendezvous.DisponibiliteService;
import jakarta.enterprise.context.RequestScoped;
import jakarta.inject.Inject;
import jakarta.ws.rs.Consumes;
import jakarta.ws.rs.DELETE;
import jakarta.ws.rs.GET;
import jakarta.ws.rs.POST;
import jakarta.ws.rs.PUT;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.PathParam;
import jakarta.ws.rs.Produces;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;
import java.util.ArrayList;
import java.util.List;

// The logged-in doctor's weekly slots (reserved to MEDECIN in web.xml: /api/medecin/*).
// All the rules (owner, end > start, no overlap) are in DisponibiliteService.
//   GET    /api/medecin/disponibilites        -> list
//   POST   /api/medecin/disponibilites        -> add      (201)
//   PUT    /api/medecin/disponibilites/{id}   -> edit
//   DELETE /api/medecin/disponibilites/{id}   -> delete   (204)
@Path("/medecin/disponibilites")
@RequestScoped
@Produces(MediaType.APPLICATION_JSON)
@Consumes(MediaType.APPLICATION_JSON)
public class DisponibiliteResource {

    @Inject
    private DisponibiliteService disponibiliteService;

    @GET
    public List<DisponibiliteDTO> lister() {
        List<DisponibiliteDTO> liste = new ArrayList<>();
        for (Disponibilite d : disponibiliteService.mesDisponibilites()) {
            liste.add(DisponibiliteDTO.from(d));
        }
        return liste;
    }

    @POST
    public Response ajouter(DisponibiliteDTO dto) {
        Disponibilite d = disponibiliteService.ajouter(dto.jourSemaine(), dto.heureDebut(), dto.heureFin());
        return Response.status(Response.Status.CREATED).entity(DisponibiliteDTO.from(d)).build();
    }

    @PUT
    @Path("/{id}")
    public DisponibiliteDTO modifier(@PathParam("id") Long id, DisponibiliteDTO dto) {
        Disponibilite d = disponibiliteService.modifier(id, dto.jourSemaine(), dto.heureDebut(), dto.heureFin());
        return DisponibiliteDTO.from(d);
    }

    @DELETE
    @Path("/{id}")
    public Response supprimer(@PathParam("id") Long id) {
        disponibiliteService.supprimer(id);
        return Response.noContent().build();
    }
}
