package com.auto.telemedicine.repository.dossier;

import com.auto.telemedicine.entity.DossierMedical;
import com.auto.telemedicine.repository.GenericRepository;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.transaction.Transactional;

@ApplicationScoped
@Transactional
public class DossierMedicalRepository extends GenericRepository<DossierMedical, Long> {

    public DossierMedicalRepository() {
        super(DossierMedical.class);
    }

    // The record of a patient, or null
    public DossierMedical findByPatient(Long patientId) {
        return em.createQuery("SELECT d FROM DossierMedical d WHERE d.patient.id = :id", DossierMedical.class)
                .setParameter("id", patientId)
                .getResultStream()
                .findFirst()
                .orElse(null);
    }
}
