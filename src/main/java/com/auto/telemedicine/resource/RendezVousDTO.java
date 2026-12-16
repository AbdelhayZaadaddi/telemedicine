package com.auto.telemedicine.resource;

import com.auto.telemedicine.entity.RendezVous;

import java.time.LocalDateTime;

// An appointment as sent by the API
public record RendezVousDTO(Long id, Long medecinId, LocalDateTime dateHeure, Short dureeMin,
                            String motif, String statut, String lienVisio) {

    public static RendezVousDTO from(RendezVous r) {
        return new RendezVousDTO(r.getId(), r.getMedecin().getId(), r.getDateHeure(), r.getDureeMin(),
                r.getMotif(), r.getStatut().name(), r.getLienVisio());
    }
}
