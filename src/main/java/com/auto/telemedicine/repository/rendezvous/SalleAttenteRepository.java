package com.auto.telemedicine.repository.rendezvous;

import com.auto.telemedicine.entity.SalleAttente;
import com.auto.telemedicine.repository.GenericRepository;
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

    // Today's entries where this patient is still waiting or just called
    public List<SalleAttente> findEnAttente(String emailPatient, LocalDate jour) {
        LocalDateTime debut = jour.atStartOfDay();
        return em.createQuery(
                        "SELECT s FROM SalleAttente s WHERE s.rendezVous.patient.email = :email "
                                + "AND s.statut IN (com.auto.telemedicine.entity.enums.StatutAttente.EN_ATTENTE, "
                                + "com.auto.telemedicine.entity.enums.StatutAttente.APPELE) "
                                + "AND s.rendezVous.dateHeure >= :debut AND s.rendezVous.dateHeure < :fin",
                        SalleAttente.class)
                .setParameter("email", emailPatient)
                .setParameter("debut", debut)
                .setParameter("fin", debut.plusDays(1))
                .getResultList();
    }

    // true if the doctor already called a patient and the consultation is not over
    public boolean estOccupe(Long medecinId, LocalDate jour) {
        LocalDateTime debut = jour.atStartOfDay();
        return em.createQuery(
                        "SELECT COUNT(s) FROM SalleAttente s "
                                + "WHERE s.rendezVous.medecin.id = :medecinId "
                                + "AND s.statut IN (com.auto.telemedicine.entity.enums.StatutAttente.APPELE, "
                                + "com.auto.telemedicine.entity.enums.StatutAttente.EN_CONSULTATION) "
                                + "AND s.rendezVous.statut IN (com.auto.telemedicine.entity.enums.StatutRdv.CONFIRME, "
                                + "com.auto.telemedicine.entity.enums.StatutRdv.EN_COURS) "
                                + "AND s.rendezVous.dateHeure >= :debut AND s.rendezVous.dateHeure < :fin", Long.class)
                .setParameter("medecinId", medecinId)
                .setParameter("debut", debut)
                .setParameter("fin", debut.plusDays(1))
                .getSingleResult() > 0;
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
