package com.auto.telemedicine.repository;

import com.auto.telemedicine.entity.Ordonnance;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.transaction.Transactional;

@ApplicationScoped
@Transactional
public class OrdonnanceRepository extends GenericRepository<Ordonnance, Long> {

    public OrdonnanceRepository() {
        super(Ordonnance.class);
    }

    // The next number of the database sequence: never given twice
    public long prochainNumero() {
        return ((Number) em.createNativeQuery("SELECT nextval('ordonnance_numero_seq')")
                .getSingleResult()).longValue();
    }
}
