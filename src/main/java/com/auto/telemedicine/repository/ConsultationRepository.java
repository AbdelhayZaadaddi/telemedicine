package com.auto.telemedicine.repository;

import com.auto.telemedicine.entity.Consultation;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.transaction.Transactional;

@ApplicationScoped
@Transactional
public class ConsultationRepository extends GenericRepository<Consultation, Long> {

    public ConsultationRepository() {
        super(Consultation.class);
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
