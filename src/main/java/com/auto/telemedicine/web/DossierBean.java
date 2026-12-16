package com.auto.telemedicine.web;

import com.auto.telemedicine.service.DossierService;
import com.auto.telemedicine.service.FicheDossier;
import jakarta.annotation.PostConstruct;
import jakarta.faces.context.FacesContext;
import jakarta.faces.view.ViewScoped;
import jakarta.inject.Inject;
import jakarta.inject.Named;

import java.io.Serializable;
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

    public String getOnglet() {
        return onglet;
    }
}
