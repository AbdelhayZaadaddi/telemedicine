package com.auto.telemedicine.web.admin;

import com.auto.telemedicine.entity.Medicament;
import com.auto.telemedicine.service.admin.AdminMedicamentService;
import com.auto.telemedicine.web.commun.Messages;
import jakarta.faces.view.ViewScoped;
import jakarta.inject.Inject;
import jakarta.inject.Named;
import java.io.Serializable;
import java.util.List;

// Page "Médicaments" of the administrator (admin/medicaments.xhtml)
@Named
@ViewScoped // remembers which medicine is being edited
public class AdminMedicamentBean implements Serializable {

    @Inject
    private AdminMedicamentService service;

    private Integer id; // null = adding a new one
    private String denomination;
    private String forme;
    private String dosage;
    private String recherche;

    public List<Medicament> getMedicaments() {
        return service.lister(recherche);
    }

    // "Filtrer": the list is read again with the new text
    public void rechercher() {
    }

    public void modifier(Medicament m) {
        id = m.getId();
        denomination = m.getDenomination();
        forme = m.getForme();
        dosage = m.getDosage();
    }

    public void annuler() {
        id = null;
        denomination = null;
        forme = null;
        dosage = null;
    }

    public void enregistrer() {
        if (Messages.executer(() -> service.enregistrer(id, denomination, forme, dosage), "Médicament enregistré.")) {
            annuler();
        }
    }

    public void supprimer(Integer medicamentId) {
        if (Messages.executer(() -> service.supprimer(medicamentId), "Médicament supprimé.")) {
            annuler();
        }
    }

    public Integer getId() {
        return id;
    }

    public String getDenomination() {
        return denomination;
    }

    public void setDenomination(String denomination) {
        this.denomination = denomination;
    }

    public String getForme() {
        return forme;
    }

    public void setForme(String forme) {
        this.forme = forme;
    }

    public String getDosage() {
        return dosage;
    }

    public void setDosage(String dosage) {
        this.dosage = dosage;
    }

    public String getRecherche() {
        return recherche;
    }

    public void setRecherche(String recherche) {
        this.recherche = recherche;
    }
}
