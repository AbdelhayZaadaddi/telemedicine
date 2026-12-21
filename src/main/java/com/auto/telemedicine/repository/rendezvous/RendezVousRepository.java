package com.auto.telemedicine.repository.rendezvous;

import com.auto.telemedicine.entity.Patient;
import com.auto.telemedicine.entity.RendezVous;
import com.auto.telemedicine.repository.GenericRepository;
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

    // A doctor's day for the agenda: cancelled excluded, patient loaded, earliest first
    public List<RendezVous> findAgenda(Long medecinId, LocalDate jour) {
        return em.createQuery(
                        "SELECT r FROM RendezVous r JOIN FETCH r.patient WHERE r.medecin.id = :medecinId "
                                + "AND r.statut <> com.auto.telemedicine.entity.enums.StatutRdv.ANNULE "
                                + "AND r.dateHeure >= :debut AND r.dateHeure < :fin ORDER BY r.dateHeure",
                        RendezVous.class)
                .setParameter("medecinId", medecinId)
                .setParameter("debut", jour.atStartOfDay())
                .setParameter("fin", jour.plusDays(1).atStartOfDay())
                .getResultList();
    }

    // The patients who have an appointment (not cancelled) with a doctor, by name.
    // nom filters on the first or last name; "" = everybody.
    public List<Patient> findPatientsDuMedecin(Long medecinId, String nom) {
        return em.createQuery(
                        "SELECT p FROM Patient p WHERE EXISTS (SELECT r FROM RendezVous r "
                                + "WHERE r.patient = p AND r.medecin.id = :medecinId "
                                + "AND r.statut <> com.auto.telemedicine.entity.enums.StatutRdv.ANNULE) "
                                + "AND LOWER(CONCAT(p.prenom, ' ', p.nom)) LIKE :nom "
                                + "ORDER BY p.nom, p.prenom", Patient.class)
                .setParameter("medecinId", medecinId)
                .setParameter("nom", "%" + nom.toLowerCase() + "%")
                .getResultList();
    }

    // true if this patient has an appointment (not cancelled) with this doctor
    public boolean existeEntre(Long medecinId, Long patientId) {
        return em.createQuery(
                        "SELECT COUNT(r) FROM RendezVous r WHERE r.medecin.id = :medecinId "
                                + "AND r.patient.id = :patientId "
                                + "AND r.statut <> com.auto.telemedicine.entity.enums.StatutRdv.ANNULE", Long.class)
                .setParameter("medecinId", medecinId)
                .setParameter("patientId", patientId)
                .getSingleResult() > 0;
    }

    // Sends the pending changes to the database now
    public void flush() {
        em.flush();
    }

    // All the appointments of a patient, oldest first, with the doctor and specialty loaded
    public List<RendezVous> findByPatient(Long patientId) {
        return em.createQuery(
                        "SELECT r FROM RendezVous r JOIN FETCH r.medecin "
                                + "WHERE r.patient.id = :patientId ORDER BY r.dateHeure", RendezVous.class)
                .setParameter("patientId", patientId)
                .getResultList();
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
