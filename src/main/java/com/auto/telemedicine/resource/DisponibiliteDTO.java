package com.auto.telemedicine.resource;

import com.auto.telemedicine.entity.Disponibilite;

import java.time.LocalTime;

// What the API sends and receives for one slot, as JSON:
// {"id":1,"jourSemaine":1,"heureDebut":"09:00:00","heureFin":"12:00:00"}
// We never send the entity itself: it has a lazy link to the doctor that JSON can't read.
public record DisponibiliteDTO(Long id, Short jourSemaine, LocalTime heureDebut, LocalTime heureFin) {

    public static DisponibiliteDTO from(Disponibilite d) {
        return new DisponibiliteDTO(d.getId(), d.getJourSemaine(), d.getHeureDebut(), d.getHeureFin());
    }
}
