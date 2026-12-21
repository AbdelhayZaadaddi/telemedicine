package com.auto.telemedicine.web.admin;

import com.auto.telemedicine.entity.Specialite;
import com.auto.telemedicine.service.admin.AdminSpecialiteService;
import com.auto.telemedicine.web.commun.Messages;
import jakarta.faces.view.ViewScoped;
import jakarta.inject.Inject;
import jakarta.inject.Named;
import java.io.Serializable;
import java.util.List;

// Page "Spécialités" of the administrator (admin/specialites.xhtml)
@Named
@ViewScoped // remembers which specialty is being edited
public class AdminSpecialiteBean implements Serializable {

    @Inject
    private AdminSpecialiteService service;

    private Integer id; // null = adding a new one
    private String libelle;

    public List<Specialite> getSpecialites() {
        return service.lister();
    }

    public void modifier(Specialite s) {
        id = s.getId();
        libelle = s.getLibelle();
    }

    public void annuler() {
        id = null;
        libelle = null;
    }

    public void enregistrer() {
        if (Messages.executer(() -> service.enregistrer(id, libelle), "Spécialité enregistrée.")) {
            annuler();
        }
    }

    public void supprimer(Integer specialiteId) {
        if (Messages.executer(() -> service.supprimer(specialiteId), "Spécialité supprimée.")) {
            annuler();
        }
    }

    public Integer getId() {
        return id;
    }

    public String getLibelle() {
        return libelle;
    }

    public void setLibelle(String libelle) {
        this.libelle = libelle;
    }
}
