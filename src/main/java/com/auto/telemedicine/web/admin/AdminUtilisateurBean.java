package com.auto.telemedicine.web.admin;

import com.auto.telemedicine.entity.Medecin;
import com.auto.telemedicine.entity.Specialite;
import com.auto.telemedicine.entity.Utilisateur;
import com.auto.telemedicine.entity.enums.Role;
import com.auto.telemedicine.service.admin.AdminUtilisateurService;
import com.auto.telemedicine.web.commun.Messages;
import jakarta.faces.view.ViewScoped;
import jakarta.inject.Inject;
import jakarta.inject.Named;
import java.io.Serializable;
import java.util.List;

// Page "Utilisateurs" of the administrator (admin/utilisateurs.xhtml)
@Named
@ViewScoped
public class AdminUtilisateurBean implements Serializable {

    @Inject
    private AdminUtilisateurService service;

    // Filters
    private Role role; // null = every role
    private String recherche;

    // New doctor
    private Medecin medecin = new Medecin();
    private Integer specialiteId;
    private String motDePasse;

    // Password reset
    private Utilisateur choisi;
    private String nouveauMotDePasse;

    public List<Utilisateur> getUtilisateurs() {
        return service.rechercher(role, recherche);
    }

    public void rechercher() {
    }

    public void creerMedecin() {
        if (Messages.executer(() -> service.creerMedecin(medecin, specialiteId, motDePasse), "Compte médecin créé.")) {
            medecin = new Medecin();
            specialiteId = null;
        }
        motDePasse = null;
    }

    public void changerActivation(Long id) {
        Messages.executer(() -> service.changerActivation(id), "Compte mis à jour.");
    }

    public void choisir(Utilisateur utilisateur) {
        choisi = utilisateur;
    }

    public void annuler() {
        choisi = null;
    }

    public void reinitialiser() {
        if (Messages.executer(() -> service.reinitialiserMotDePasse(choisi.getId(), nouveauMotDePasse),
                "Mot de passe réinitialisé.")) {
            choisi = null;
        }
        nouveauMotDePasse = null;
    }

    public Role[] getRoles() {
        return Role.values();
    }

    public List<Specialite> getSpecialites() {
        return service.specialites();
    }

    public Role getRole() {
        return role;
    }

    public void setRole(Role role) {
        this.role = role;
    }

    public String getRecherche() {
        return recherche;
    }

    public void setRecherche(String recherche) {
        this.recherche = recherche;
    }

    public Medecin getMedecin() {
        return medecin;
    }

    public Integer getSpecialiteId() {
        return specialiteId;
    }

    public void setSpecialiteId(Integer specialiteId) {
        this.specialiteId = specialiteId;
    }

    public String getMotDePasse() {
        return motDePasse;
    }

    public void setMotDePasse(String motDePasse) {
        this.motDePasse = motDePasse;
    }

    public Utilisateur getChoisi() {
        return choisi;
    }

    public String getNouveauMotDePasse() {
        return nouveauMotDePasse;
    }

    public void setNouveauMotDePasse(String nouveauMotDePasse) {
        this.nouveauMotDePasse = nouveauMotDePasse;
    }
}
