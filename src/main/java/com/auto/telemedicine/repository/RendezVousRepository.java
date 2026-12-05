package com.auto.telemedicine.repository;

import com.auto.telemedicine.entity.RendezVous;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.transaction.Transactional;

@ApplicationScoped
@Transactional
public class RendezVousRepository extends GenericRepository<RendezVous, Long> {

    public RendezVousRepository() {
        super(RendezVous.class);
    }
}
