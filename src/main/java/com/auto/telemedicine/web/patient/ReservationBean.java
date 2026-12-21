package com.auto.telemedicine.web.patient;

import com.auto.telemedicine.entity.Medecin;
import com.auto.telemedicine.entity.RendezVous;
import com.auto.telemedicine.service.rendezvous.CalculCreneaux;
import com.auto.telemedicine.service.rendezvous.Creneau;
import com.auto.telemedicine.service.rendezvous.CreneauPrisException;
import com.auto.telemedicine.service.rendezvous.CreneauService;
import com.auto.telemedicine.service.rendezvous.RechercheMedecinService;
import com.auto.telemedicine.service.rendezvous.RendezVousService;
import jakarta.annotation.PostConstruct;
import jakarta.faces.application.FacesMessage;
import jakarta.faces.context.FacesContext;
import jakarta.faces.view.ViewScoped;
import jakarta.inject.Inject;
import jakarta.inject.Named;
import java.io.Serializable;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Map;

// Page "Récapitulatif" (patient/reserver.xhtml): confirm the chosen slot
@Named
@ViewScoped // lives as long as the page is open, so the chosen slot is not lost on "Confirmer"
public class ReservationBean implements Serializable {

    private static final DateTimeFormatter FORMAT_JOUR =
            DateTimeFormatter.ofPattern("EEEE d MMMM yyyy", Locale.FRENCH);

    @Inject
    private RendezVousService rendezVousService;

    @Inject
    private RechercheMedecinService rechercheService;

    @Inject
    private CreneauService creneauService;

    // The chosen slot, given by the URL
    private Long medecinId;
    private String date;   // 2026-12-21
    private String heure;  // 09:00
    private String motif;

    private transient Medecin medecin; // reloaded if needed
    private boolean creneauPris;

    @PostConstruct
    public void lireUrl() {
        Map<String, String> url = FacesContext.getCurrentInstance().getExternalContext().getRequestParameterMap();
        try {
            if (url.containsKey("medecin")) {
                medecinId = Long.valueOf(url.get("medecin"));
            }
        } catch (NumberFormatException e) {
            medecinId = null; // wrong value typed in the URL
        }
        date = url.get("date");
        heure = url.get("heure");
    }

    // null if the URL is incomplete or wrong
    public Medecin getMedecin() {
        if (medecin == null && medecinId != null && getDateHeure() != null) {
            medecin = rechercheService.trouver(medecinId);
        }
        return medecin;
    }

    private LocalDateTime getDateHeure() {
        try {
            if (date == null || heure == null) {
                return null;
            }
            return LocalDate.parse(date).atTime(LocalTime.parse(heure));
        } catch (DateTimeParseException e) {
            return null;
        }
    }

    // "lundi 21 décembre 2026"
    public String getJourTexte() {
        return getDateHeure().format(FORMAT_JOUR);
    }

    public int getDuree() {
        return CalculCreneaux.DUREE_MIN;
    }

    // Offered when the chosen slot has just been taken
    public List<Creneau> getCreneauxRestants() {
        List<Creneau> libres = new ArrayList<>();
        for (Creneau creneau : creneauService.creneaux(medecinId, getDateHeure().toLocalDate())) {
            if (creneau.libre()) {
                libres.add(creneau);
            }
        }
        return libres;
    }

    public boolean isCreneauPris() {
        return creneauPris;
    }

    // "Confirmer" button
    public String confirmer() {
        FacesContext context = FacesContext.getCurrentInstance();
        creneauPris = false;
        try {
            RendezVous rdv = rendezVousService.reserver(medecinId, getDateHeure(), motif);
            context.getExternalContext().getFlash().setKeepMessages(true);
            context.addMessage(null, new FacesMessage(FacesMessage.SEVERITY_INFO,
                    "Rendez-vous réservé. Lien de la visio : " + rdv.getLienVisio(), null));
            return "/patient/rechercher?faces-redirect=true";
        } catch (IllegalArgumentException e) {
            creneauPris = e instanceof CreneauPrisException;
            context.addMessage(null, new FacesMessage(FacesMessage.SEVERITY_ERROR, e.getMessage(), null));
            return null;
        }
    }

    public Long getMedecinId() {
        return medecinId;
    }

    public String getDate() {
        return date;
    }

    public String getHeure() {
        return heure;
    }

    public String getMotif() {
        return motif;
    }

    public void setMotif(String motif) {
        this.motif = motif;
    }
}
