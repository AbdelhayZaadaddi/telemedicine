package com.auto.telemedicine.repository;

import com.auto.telemedicine.entity.Specialite;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.transaction.Transactional;

import java.util.List;

@ApplicationScoped
@Transactional
public class SpecialiteRepository extends GenericRepository<Specialite, Integer> {

    public SpecialiteRepository() {
        super(Specialite.class);
    }

    // All the specialties in alphabetical order (for the drop-down list)
    public List<Specialite> findAllTriees() {
        return em.createQuery("SELECT s FROM Specialite s ORDER BY s.libelle", Specialite.class)
                .getResultList();
    }
}
