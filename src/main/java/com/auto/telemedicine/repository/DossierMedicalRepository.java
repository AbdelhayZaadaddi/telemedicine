package com.auto.telemedicine.repository;

import com.auto.telemedicine.entity.DossierMedical;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.transaction.Transactional;

@ApplicationScoped
@Transactional
public class DossierMedicalRepository extends GenericRepository<DossierMedical, Long> {

    public DossierMedicalRepository() {
        super(DossierMedical.class);
    }
}
