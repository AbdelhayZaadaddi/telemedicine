package com.auto.telemedicine.repository.dossier;

import com.auto.telemedicine.entity.Consultation;
import com.auto.telemedicine.repository.GenericRepository;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.transaction.Transactional;
import java.util.List;

@ApplicationScoped
@Transactional
public class ConsultationRepository extends GenericRepository<Consultation, Long> {

    public ConsultationRepository() {
        super(Consultation.class);
    }

    // The consultations of a medical record, newest first
    public List<Consultation> findByDossier(Long dossierId) {
        return em.createQuery("SELECT c FROM Consultation c JOIN FETCH c.rendezVous "
                        + "WHERE c.dossier.id = :id ORDER BY c.debut DESC", Consultation.class)
                .setParameter("id", dossierId)
                .getResultList();
    }

    // The consultation of an appointment, or null (there is at most one)
    public Consultation findByRendezVous(Long rendezVousId) {
        return em.createQuery("SELECT c FROM Consultation c WHERE c.rendezVous.id = :id", Consultation.class)
                .setParameter("id", rendezVousId)
                .getResultStream()
                .findFirst()
                .orElse(null);
    }
}
