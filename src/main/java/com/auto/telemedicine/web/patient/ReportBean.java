package com.auto.telemedicine.web.patient;

import com.auto.telemedicine.entity.RendezVous;
import com.auto.telemedicine.service.rendezvous.Creneau;
import com.auto.telemedicine.service.rendezvous.CreneauService;
import com.auto.telemedicine.service.rendezvous.RendezVousService;
import jakarta.annotation.PostConstruct;
import jakarta.faces.application.FacesMessage;
import jakarta.faces.context.FacesContext;
import jakarta.faces.view.ViewScoped;
import jakarta.inject.Inject;
import jakarta.inject.Named;
import java.io.Serializable;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.List;

// Page "Reporter" (patient/reporter.xhtml): choose another slot of the same doctor
@Named
@ViewScoped // keeps the appointment's id while the page is open
public class ReportBean implements Serializable {

    @Inject
    private RendezVousService rendezVousService;

    @Inject
    private CreneauService creneauService;

    private Long rendezVousId;
    private LocalDate date;

    @PostConstruct
    public void lireUrl() {
        try {
            rendezVousId = Long.valueOf(FacesContext.getCurrentInstance()
                    .getExternalContext().getRequestParameterMap().get("rdv"));
        } catch (NumberFormatException e) {
            rendezVousId = null; // missing or wrong value in the URL
        }
        date = LocalDate.now();
    }

    // null if the URL is wrong or the appointment can no longer be moved
    public RendezVous getRendezVous() {
        if (rendezVousId == null) {
            return null;
        }
        try {
            return rendezVousService.monRendezVousAVenir(rendezVousId);
        } catch (IllegalArgumentException e) {
            return null;
        }
    }

    public List<Creneau> getCreneauxLibres() {
        List<Creneau> libres = new ArrayList<>();
        for (Creneau creneau : creneauService.creneaux(getRendezVous().getMedecin().getId(), date)) {
            if (creneau.libre()) {
                libres.add(creneau);
            }
        }
        return libres;
    }

    // "Voir" button: the page is simply shown again with the slots of the new date
    public void voir() {
    }

    // One button per free slot
    public String reporter(LocalTime heure) {
        FacesContext context = FacesContext.getCurrentInstance();
        try {
            rendezVousService.reporter(rendezVousId, date.atTime(heure));
        } catch (IllegalArgumentException e) {
            context.addMessage(null, new FacesMessage(FacesMessage.SEVERITY_ERROR, e.getMessage(), null));
            return null;
        }
        context.getExternalContext().getFlash().setKeepMessages(true);
        context.addMessage(null, new FacesMessage(FacesMessage.SEVERITY_INFO, "Rendez-vous reporté.", null));
        return "/patient/rendez-vous?faces-redirect=true";
    }

    public LocalDate getDate() {
        return date;
    }

    public void setDate(LocalDate date) {
        this.date = date == null ? LocalDate.now() : date;
    }
}
