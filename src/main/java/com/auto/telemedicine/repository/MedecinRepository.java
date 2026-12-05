package com.auto.telemedicine.repository;

import com.auto.telemedicine.entity.Medecin;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.transaction.Transactional;

@ApplicationScoped
@Transactional
public class MedecinRepository extends GenericRepository<Medecin, Long> {

    public MedecinRepository() {
        super(Medecin.class);
    }
}
