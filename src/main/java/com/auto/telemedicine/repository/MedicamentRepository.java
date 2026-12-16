package com.auto.telemedicine.repository;

import com.auto.telemedicine.entity.Medicament;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.transaction.Transactional;

import java.util.List;

@ApplicationScoped
@Transactional
public class MedicamentRepository extends GenericRepository<Medicament, Integer> {

    public MedicamentRepository() {
        super(Medicament.class);
    }

    // Medicines whose name contains the text ("" = all), by name
    public List<Medicament> rechercher(String texte) {
        return em.createQuery("SELECT m FROM Medicament m WHERE LOWER(m.denomination) LIKE :texte "
                        + "ORDER BY m.denomination, m.dosage", Medicament.class)
                .setParameter("texte", "%" + texte.toLowerCase() + "%")
                .getResultList();
    }
}
