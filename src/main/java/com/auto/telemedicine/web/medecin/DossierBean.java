package com.auto.telemedicine.web.medecin;

import com.auto.telemedicine.entity.DossierMedical;
import com.auto.telemedicine.service.dossier.DossierService;
import com.auto.telemedicine.service.dossier.FicheDossier;
import jakarta.annotation.PostConstruct;
import jakarta.faces.application.FacesMessage;
import jakarta.faces.context.FacesContext;
import jakarta.faces.view.ViewScoped;
import jakarta.inject.Inject;
import jakarta.inject.Named;
import java.io.Serializable;
import java.util.List;
import java.util.Map;

// One patient's record, seen by the doctor (medecin/dossier.xhtml?patient=..&onglet=..)
@Named
@ViewScoped
public class DossierBean implements Serializable {

    @Inject
    private DossierService dossierService;

    private Long patientId;
    private String onglet = "resume"; // resume, consultations or documents

    @PostConstruct
    public void lireUrl() {
        Map<String, String> url = FacesContext.getCurrentInstance().getExternalContext().getRequestParameterMap();
        try {
            patientId = Long.valueOf(url.get("patient"));
        } catch (NumberFormatException e) {
            patientId = null; // the service refuses
        }
        if (url.containsKey("onglet")) {
            onglet = url.get("onglet");
        }
    }

    // The service checks the rights on every call
    public FicheDossier getFiche() {
        return dossierService.dossierDe(patientId);
    }

    public Long getPatientId() {
        return patientId;
    }

    public String getOnglet() {
        return onglet;
    }

    // ----- Editing the medical information -----

    private boolean edition;
    private String groupeSanguin;
    private String antecedents;
    private String allergies;
    private String traitements;

    public void modifier() {
        DossierMedical dossier = getFiche().dossier();
        if (dossier != null) {
            groupeSanguin = dossier.getGroupeSanguin();
            antecedents = dossier.getAntecedents();
            allergies = dossier.getAllergies();
            traitements = dossier.getTraitementsEnCours();
        }
        edition = true;
    }

    public void annuler() {
        edition = false;
    }

    public void enregistrer() {
        try {
            dossierService.modifierInfos(patientId, groupeSanguin, antecedents, allergies, traitements);
            edition = false;
            message(FacesMessage.SEVERITY_INFO, "Dossier mis à jour.");
        } catch (IllegalArgumentException e) {
            message(FacesMessage.SEVERITY_ERROR, e.getMessage());
        }
    }

    private void message(FacesMessage.Severity gravite, String texte) {
        FacesContext.getCurrentInstance().addMessage(null, new FacesMessage(gravite, texte, null));
    }

    public List<String> getGroupesSanguins() {
        return DossierService.GROUPES_SANGUINS;
    }

    public boolean isEdition() {
        return edition;
    }

    public String getGroupeSanguin() {
        return groupeSanguin;
    }

    public void setGroupeSanguin(String groupeSanguin) {
        this.groupeSanguin = groupeSanguin;
    }

    public String getAntecedents() {
        return antecedents;
    }

    public void setAntecedents(String antecedents) {
        this.antecedents = antecedents;
    }

    public String getAllergies() {
        return allergies;
    }

    public void setAllergies(String allergies) {
        this.allergies = allergies;
    }

    public String getTraitements() {
        return traitements;
    }

    public void setTraitements(String traitements) {
        this.traitements = traitements;
    }
}
