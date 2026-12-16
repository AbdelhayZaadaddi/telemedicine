package com.auto.telemedicine.web;

import com.auto.telemedicine.service.DossierService;
import com.auto.telemedicine.service.FicheDossier;
import jakarta.enterprise.context.RequestScoped;
import jakarta.inject.Inject;
import jakarta.inject.Named;

// Page "Mon dossier médical" of the patient (patient/dossier.xhtml)
@Named
@RequestScoped
public class MonDossierBean {

    @Inject
    private DossierService dossierService;

    private FicheDossier fiche; // loaded once per request

    public FicheDossier getFiche() {
        if (fiche == null) {
            fiche = dossierService.monDossier();
        }
        return fiche;
    }
}
