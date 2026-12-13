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
    // jour: 1 (Monday) to 7 (Sunday), keeps the doctors who work that day of the week.
    // The values are always given with setParameter (never glued into the query),
    // so what the user types cannot change the query (no SQL injection).
    public List<Medecin> rechercher(Integer specialiteId, Short jour, String nom) {
        // JOIN FETCH: loads the specialty now, because the page displays it
        String jpql = "SELECT m FROM Medecin m JOIN FETCH m.specialite WHERE m.actif = true";
        if (specialiteId != null) {
            jpql += " AND m.specialite.id = :specialiteId";
        }
        if (jour != null) {
            jpql += " AND EXISTS (SELECT d FROM Disponibilite d WHERE d.medecin = m AND d.jourSemaine = :jour)";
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
        if (jour != null) {
            query.setParameter("jour", jour);
        }
        if (nom != null) {
            query.setParameter("nom", "%" + nom.toLowerCase() + "%");
        }
        return query.getResultList();
    }
}
