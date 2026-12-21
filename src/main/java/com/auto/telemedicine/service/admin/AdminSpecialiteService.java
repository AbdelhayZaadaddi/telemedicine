package com.auto.telemedicine.service.admin;

import com.auto.telemedicine.entity.Specialite;
import com.auto.telemedicine.repository.utilisateur.SpecialiteRepository;
import com.auto.telemedicine.security.CurrentUser;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import jakarta.transaction.Transactional;
import java.util.List;

// Specialties, managed by the administrator
@ApplicationScoped
@Transactional
public class AdminSpecialiteService {

    @Inject
    private CurrentUser currentUser;

    @Inject
    private SpecialiteRepository specialiteRepository;

    public List<Specialite> lister() {
        currentUser.exigerAdmin();
        return specialiteRepository.findAllTriees();
    }

    // id = null: new specialty
    public void enregistrer(Integer id, String libelle) {
        currentUser.exigerAdmin();
        String propre = libelle == null ? "" : libelle.trim();
        if (propre.isEmpty() || propre.length() > 100) {
            throw new IllegalArgumentException("Le nom est obligatoire (100 caractères au plus)");
        }
        if (specialiteRepository.existeLibelle(propre, id)) {
            throw new IllegalArgumentException("Cette spécialité existe déjà");
        }
        if (id == null) {
            Specialite specialite = new Specialite();
            specialite.setLibelle(propre);
            specialiteRepository.create(specialite);
        } else {
            trouver(id).setLibelle(propre);
        }
    }

    public void supprimer(Integer id) {
        currentUser.exigerAdmin();
        trouver(id);
        if (specialiteRepository.estUtilisee(id)) {
            throw new IllegalArgumentException("Impossible : des médecins ont cette spécialité");
        }
        specialiteRepository.delete(id);
    }

    private Specialite trouver(Integer id) {
        Specialite specialite = specialiteRepository.findById(id);
        if (specialite == null) {
            throw new IllegalArgumentException("Spécialité introuvable");
        }
        return specialite;
    }
}
