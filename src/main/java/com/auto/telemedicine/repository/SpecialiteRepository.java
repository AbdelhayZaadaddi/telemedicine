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

    // true if another specialty already has this name (idIgnore = null when adding)
    public boolean existeLibelle(String libelle, Integer idIgnore) {
        return em.createQuery("SELECT s FROM Specialite s WHERE LOWER(s.libelle) = :libelle", Specialite.class)
                .setParameter("libelle", libelle.toLowerCase())
                .getResultStream()
                .anyMatch(s -> !s.getId().equals(idIgnore));
    }

    public boolean estUtilisee(Integer id) {
        return em.createQuery("SELECT COUNT(m) FROM Medecin m WHERE m.specialite.id = :id", Long.class)
                .setParameter("id", id)
                .getSingleResult() > 0;
    }

    // All the specialties in alphabetical order (for the drop-down list)
    public List<Specialite> findAllTriees() {
        return em.createQuery("SELECT s FROM Specialite s ORDER BY s.libelle", Specialite.class)
                .getResultList();
    }
}
