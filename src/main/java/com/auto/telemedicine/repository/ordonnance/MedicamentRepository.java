package com.auto.telemedicine.repository.ordonnance;

import com.auto.telemedicine.entity.Medicament;
import com.auto.telemedicine.repository.GenericRepository;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.transaction.Transactional;
import java.util.List;

@ApplicationScoped
@Transactional
public class MedicamentRepository extends GenericRepository<Medicament, Integer> {

    public MedicamentRepository() {
        super(Medicament.class);
    }

    // true if the same medicine (name + form + dosage) already exists (idIgnore = null when adding)
    public boolean existe(String denomination, String forme, String dosage, Integer idIgnore) {
        for (Medicament m : rechercher(denomination)) {
            boolean identique = m.getDenomination().equalsIgnoreCase(denomination)
                    && egal(m.getForme(), forme)
                    && egal(m.getDosage(), dosage);
            if (identique && !m.getId().equals(idIgnore)) {
                return true;
            }
        }
        return false;
    }

    public boolean estPrescrit(Integer id) {
        return em.createQuery("SELECT COUNT(l) FROM LigneOrdonnance l WHERE l.medicament.id = :id", Long.class)
                .setParameter("id", id)
                .getSingleResult() > 0;
    }

    private static boolean egal(String a, String b) {
        return a == null ? b == null : a.equalsIgnoreCase(b);
    }

    // Medicines whose name contains the text ("" = all), by name
    public List<Medicament> rechercher(String texte) {
        return em.createQuery("SELECT m FROM Medicament m WHERE LOWER(m.denomination) LIKE :texte "
                        + "ORDER BY m.denomination, m.dosage", Medicament.class)
                .setParameter("texte", "%" + texte.toLowerCase() + "%")
                .getResultList();
    }
}
