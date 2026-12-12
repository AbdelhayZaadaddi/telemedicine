package com.auto.telemedicine.repository;

import com.auto.telemedicine.entity.Utilisateur;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.transaction.Transactional;

// Works for every kind of user: Patient, Medecin and admin (JPA returns the right subclass)
@ApplicationScoped
@Transactional
public class UtilisateurRepository extends GenericRepository<Utilisateur, Long> {

    public UtilisateurRepository() {
        super(Utilisateur.class);
    }

    // Returns the user with this email, or null if there is none
    public Utilisateur findByEmail(String email) {
        return em.createQuery("SELECT u FROM Utilisateur u WHERE u.email = :email", Utilisateur.class)
                .setParameter("email", email)
                .getResultStream()
                .findFirst()
                .orElse(null);
    }
}
