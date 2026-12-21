package com.auto.telemedicine.repository.ordonnance;

import com.auto.telemedicine.entity.Ordonnance;
import com.auto.telemedicine.repository.GenericRepository;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.transaction.Transactional;
import java.util.List;

@ApplicationScoped
@Transactional
public class OrdonnanceRepository extends GenericRepository<Ordonnance, Long> {

    public OrdonnanceRepository() {
        super(Ordonnance.class);
    }

    // The prescriptions of a patient, newest first
    public List<Ordonnance> findByPatient(Long patientId) {
        return em.createQuery("SELECT o FROM Ordonnance o WHERE o.consultation.rendezVous.patient.id = :id "
                        + "ORDER BY o.dateEmission DESC, o.id DESC", Ordonnance.class)
                .setParameter("id", patientId)
                .getResultList();
    }

    // The prescriptions written by a doctor, newest first
    public List<Ordonnance> findByMedecin(Long medecinId) {
        return em.createQuery("SELECT o FROM Ordonnance o WHERE o.consultation.rendezVous.medecin.id = :id "
                        + "ORDER BY o.dateEmission DESC, o.id DESC", Ordonnance.class)
                .setParameter("id", medecinId)
                .getResultList();
    }

    // The next number of the database sequence: never given twice
    public long prochainNumero() {
        return ((Number) em.createNativeQuery("SELECT nextval('ordonnance_numero_seq')")
                .getSingleResult()).longValue();
    }
}
