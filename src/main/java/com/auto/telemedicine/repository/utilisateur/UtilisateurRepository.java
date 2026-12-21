package com.auto.telemedicine.repository.utilisateur;

import com.auto.telemedicine.entity.Utilisateur;
import com.auto.telemedicine.entity.enums.Role;
import com.auto.telemedicine.repository.GenericRepository;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.persistence.TypedQuery;
import jakarta.transaction.Transactional;
import java.util.List;

// Works for every kind of user: Patient, Medecin and admin (JPA returns the right subclass)
@ApplicationScoped
@Transactional
public class UtilisateurRepository extends GenericRepository<Utilisateur, Long> {

    public UtilisateurRepository() {
        super(Utilisateur.class);
    }

    // Users by name. role = null: every role. texte = "": everybody.
    public List<Utilisateur> rechercher(Role role, String texte) {
        TypedQuery<Utilisateur> requete = em.createQuery("SELECT u FROM Utilisateur u WHERE "
                        + "LOWER(CONCAT(u.prenom, ' ', u.nom, ' ', u.email)) LIKE :texte "
                        + (role == null ? "" : "AND u.role = :role ")
                        + "ORDER BY u.nom, u.prenom", Utilisateur.class)
                .setParameter("texte", "%" + texte.toLowerCase() + "%");
        if (role != null) {
            requete.setParameter("role", role);
        }
        return requete.getResultList();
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
