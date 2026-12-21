package com.auto.telemedicine.service.admin;

import com.auto.telemedicine.entity.Medicament;
import com.auto.telemedicine.repository.ordonnance.MedicamentRepository;
import com.auto.telemedicine.security.CurrentUser;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import jakarta.transaction.Transactional;
import java.util.List;

// The catalogue of medicines, managed by the administrator
@ApplicationScoped
@Transactional
public class AdminMedicamentService {

    @Inject
    private CurrentUser currentUser;

    @Inject
    private MedicamentRepository medicamentRepository;

    public List<Medicament> lister(String recherche) {
        currentUser.exigerAdmin();
        return medicamentRepository.rechercher(recherche == null ? "" : recherche.trim());
    }

    // id = null: new medicine. Form and dosage are optional.
    // A medicine already prescribed cannot change: signed prescriptions depend on it.
    public void enregistrer(Integer id, String denomination, String forme, String dosage) {
        currentUser.exigerAdmin();
        String nom = texte(denomination, 150, "Le nom");
        if (nom == null) {
            throw new IllegalArgumentException("Le nom est obligatoire");
        }
        String formePropre = texte(forme, 50, "La forme");
        String dosagePropre = texte(dosage, 50, "Le dosage");
        if (medicamentRepository.existe(nom, formePropre, dosagePropre, id)) {
            throw new IllegalArgumentException("Ce médicament existe déjà");
        }
        Medicament medicament;
        if (id == null) {
            medicament = new Medicament();
        } else {
            medicament = trouver(id);
            if (medicamentRepository.estPrescrit(id)) {
                throw new IllegalArgumentException(
                        "Impossible : ce médicament figure dans une ordonnance. Ajoutez-en un nouveau.");
            }
        }
        medicament.setDenomination(nom);
        medicament.setForme(formePropre);
        medicament.setDosage(dosagePropre);
        if (id == null) {
            medicamentRepository.create(medicament);
        }
    }

    public void supprimer(Integer id) {
        currentUser.exigerAdmin();
        trouver(id);
        if (medicamentRepository.estPrescrit(id)) {
            throw new IllegalArgumentException("Impossible : ce médicament figure dans une ordonnance");
        }
        medicamentRepository.delete(id);
    }

    private Medicament trouver(Integer id) {
        Medicament medicament = medicamentRepository.findById(id);
        if (medicament == null) {
            throw new IllegalArgumentException("Médicament introuvable");
        }
        return medicament;
    }

    // Trimmed text, null if empty
    private static String texte(String valeur, int max, String champ) {
        if (valeur == null || valeur.isBlank()) {
            return null;
        }
        if (valeur.trim().length() > max) {
            throw new IllegalArgumentException(champ + " est trop long");
        }
        return valeur.trim();
    }
}
