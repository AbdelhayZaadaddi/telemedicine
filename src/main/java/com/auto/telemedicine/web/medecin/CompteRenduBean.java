package com.auto.telemedicine.web.medecin;

import com.auto.telemedicine.service.dossier.CompteRendu;
import com.auto.telemedicine.service.dossier.ConsultationService;
import jakarta.annotation.PostConstruct;
import jakarta.faces.application.FacesMessage;
import jakarta.faces.context.FacesContext;
import jakarta.faces.view.ViewScoped;
import jakarta.inject.Inject;
import jakarta.inject.Named;
import java.io.Serializable;

// Page "Compte rendu" of one consultation (medecin/consultation.xhtml?rdv=..)
@Named
@ViewScoped
public class CompteRenduBean implements Serializable {

    @Inject
    private ConsultationService consultationService;

    private Long rendezVousId;
    private String diagnostic;
    private String texte;

    @PostConstruct
    public void charger() {
        try {
            rendezVousId = Long.valueOf(FacesContext.getCurrentInstance()
                    .getExternalContext().getRequestParameterMap().get("rdv"));
            CompteRendu compteRendu = consultationService.compteRendu(rendezVousId);
            diagnostic = compteRendu.diagnostic();
            texte = compteRendu.compteRendu();
        } catch (IllegalArgumentException e) {
            // no such consultation (NumberFormatException included): the page says so
            rendezVousId = null;
        }
    }

    // null if there is nothing to write about
    public CompteRendu getFiche() {
        return rendezVousId == null ? null : consultationService.compteRendu(rendezVousId);
    }

    public void enregistrer() {
        FacesMessage message;
        try {
            consultationService.enregistrerCompteRendu(rendezVousId, diagnostic, texte);
            message = new FacesMessage(FacesMessage.SEVERITY_INFO, "Compte rendu enregistré.", null);
        } catch (IllegalArgumentException e) {
            message = new FacesMessage(FacesMessage.SEVERITY_ERROR, e.getMessage(), null);
        }
        FacesContext.getCurrentInstance().addMessage(null, message);
    }

    public String getDiagnostic() {
        return diagnostic;
    }

    public void setDiagnostic(String diagnostic) {
        this.diagnostic = diagnostic;
    }

    public String getTexte() {
        return texte;
    }

    public void setTexte(String texte) {
        this.texte = texte;
    }
}
