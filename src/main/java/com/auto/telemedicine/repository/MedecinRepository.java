package com.auto.telemedicine.repository;

import com.auto.telemedicine.entity.Medecin;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.persistence.TypedQuery;
import jakarta.transaction.Transactional;

import java.util.List;

@ApplicationScoped
@Transactional
public class MedecinRepository extends GenericRepository<Medecin, Long> {

    public MedecinRepository() {
        super(Medecin.class);
    }

    // Active doctors matching the filters. A null filter is ignored.
    // The values are always given with setParameter (never glued into the query),
    // so what the user types cannot change the query (no SQL injection).
    public List<Medecin> rechercher(Integer specialiteId, String nom) {
        // JOIN FETCH: loads the specialty now, because the page displays it
        String jpql = "SELECT m FROM Medecin m JOIN FETCH m.specialite WHERE m.actif = true";
        if (specialiteId != null) {
            jpql += " AND m.specialite.id = :specialiteId";
        }
        if (nom != null) {
            // "karim benali" and "benali karim" both work
            jpql += " AND (LOWER(CONCAT(m.prenom, ' ', m.nom)) LIKE :nom"
                    + " OR LOWER(CONCAT(m.nom, ' ', m.prenom)) LIKE :nom)";
        }
        jpql += " ORDER BY m.nom, m.prenom";

        TypedQuery<Medecin> query = em.createQuery(jpql, Medecin.class);
        if (specialiteId != null) {
            query.setParameter("specialiteId", specialiteId);
        }
        if (nom != null) {
            query.setParameter("nom", "%" + nom.toLowerCase() + "%");
        }
        return query.getResultList();
    }
}
