package com.auto.telemedicine.repository.rendezvous;

import com.auto.telemedicine.entity.Disponibilite;
import com.auto.telemedicine.repository.GenericRepository;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.transaction.Transactional;
import java.time.LocalTime;
import java.util.List;

@ApplicationScoped
@Transactional
public class DisponibiliteRepository extends GenericRepository<Disponibilite, Long> {

    public DisponibiliteRepository() {
        super(Disponibilite.class);
    }

    // All the slots of a doctor, Monday first, then by start time
    public List<Disponibilite> findByMedecin(Long medecinId) {
        return em.createQuery(
                        "SELECT d FROM Disponibilite d WHERE d.medecin.id = :medecinId "
                                + "ORDER BY d.jourSemaine, d.heureDebut", Disponibilite.class)
                .setParameter("medecinId", medecinId)
                .getResultList();
    }

    public boolean chevauche(Long medecinId, Short jourSemaine, LocalTime debut, LocalTime fin, Long idIgnore) {
        Long nombre = em.createQuery(
                        "SELECT COUNT(d) FROM Disponibilite d "
                                + "WHERE d.medecin.id = :medecinId AND d.jourSemaine = :jour "
                                + "AND d.heureDebut < :fin AND d.heureFin > :debut "
                                + "AND d.id <> :idIgnore", Long.class)
                .setParameter("medecinId", medecinId)
                .setParameter("jour", jourSemaine)
                .setParameter("debut", debut)
                .setParameter("fin", fin)
                .setParameter("idIgnore", idIgnore)
                .getSingleResult();
        return nombre > 0;
    }
}
