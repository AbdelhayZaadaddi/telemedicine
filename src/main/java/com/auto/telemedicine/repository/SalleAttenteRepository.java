package com.auto.telemedicine.repository;

import com.auto.telemedicine.entity.SalleAttente;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.transaction.Transactional;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

@ApplicationScoped
@Transactional
public class SalleAttenteRepository extends GenericRepository<SalleAttente, Long> {

    public SalleAttenteRepository() {
        super(SalleAttente.class);
    }

    // The entry of an appointment, or null (there is at most one)
    public SalleAttente findByRendezVous(Long rendezVousId) {
        return em.createQuery("SELECT s FROM SalleAttente s WHERE s.rendezVous.id = :id", SalleAttente.class)
                .setParameter("id", rendezVousId)
                .getResultStream()
                .findFirst()
                .orElse(null);
    }

    // Patients still waiting for a doctor on one day, in order of arrival
    public List<SalleAttente> findFile(Long medecinId, LocalDate jour) {
        LocalDateTime debut = jour.atStartOfDay();
        return em.createQuery(
                        "SELECT s FROM SalleAttente s JOIN FETCH s.rendezVous "
                                + "WHERE s.rendezVous.medecin.id = :medecinId "
                                + "AND s.statut = com.auto.telemedicine.entity.enums.StatutAttente.EN_ATTENTE "
                                + "AND s.rendezVous.dateHeure >= :debut AND s.rendezVous.dateHeure < :fin "
                                + "ORDER BY s.heureArrivee", SalleAttente.class)
                .setParameter("medecinId", medecinId)
                .setParameter("debut", debut)
                .setParameter("fin", debut.plusDays(1))
                .getResultList();
    }
}
