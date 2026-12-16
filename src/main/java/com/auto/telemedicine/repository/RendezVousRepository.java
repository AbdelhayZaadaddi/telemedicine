package com.auto.telemedicine.repository;

import com.auto.telemedicine.entity.RendezVous;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.transaction.Transactional;

import java.time.LocalDate;
import java.util.List;

@ApplicationScoped
@Transactional
public class RendezVousRepository extends GenericRepository<RendezVous, Long> {

    public RendezVousRepository() {
        super(RendezVous.class);
    }

    // Appointments of a patient on one day (cancelled ones excluded)
    public List<RendezVous> findByPatientEtJour(Long patientId, LocalDate jour) {
        return em.createQuery(
                        "SELECT r FROM RendezVous r WHERE r.patient.id = :patientId "
                                + "AND r.statut <> com.auto.telemedicine.entity.enums.StatutRdv.ANNULE "
                                + "AND r.dateHeure >= :debut AND r.dateHeure < :fin", RendezVous.class)
                .setParameter("patientId", patientId)
                .setParameter("debut", jour.atStartOfDay())
                .setParameter("fin", jour.plusDays(1).atStartOfDay())
                .getResultList();
    }

    // Appointments of a doctor on one day
    public List<RendezVous> findByMedecinEtJour(Long medecinId, LocalDate jour) {
        return em.createQuery(
                        "SELECT r FROM RendezVous r WHERE r.medecin.id = :medecinId "
                                + "AND r.dateHeure >= :debut AND r.dateHeure < :fin", RendezVous.class)
                .setParameter("medecinId", medecinId)
                .setParameter("debut", jour.atStartOfDay())
                .setParameter("fin", jour.plusDays(1).atStartOfDay())
                .getResultList();
    }
}
