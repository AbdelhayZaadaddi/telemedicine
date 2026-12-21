package com.auto.telemedicine.web.patient;

import com.auto.telemedicine.entity.Medecin;
import com.auto.telemedicine.entity.Specialite;
import com.auto.telemedicine.service.rendezvous.Creneau;
import com.auto.telemedicine.service.rendezvous.CreneauService;
import com.auto.telemedicine.service.rendezvous.RechercheMedecinService;
import jakarta.annotation.PostConstruct;
import jakarta.enterprise.context.RequestScoped;
import jakarta.faces.application.FacesMessage;
import jakarta.faces.context.FacesContext;
import jakarta.inject.Inject;
import jakarta.inject.Named;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Map;

// Page "Prendre rendez-vous" (patient/rechercher.xhtml): find a doctor
@Named
@RequestScoped
public class RechercheMedecinBean {

    // What one doctor card shows. prochainJour is only filled when there is no free slot.
    public record Resultat(Medecin medecin, List<Creneau> creneaux, LocalDate prochainJour) {
    }

    private static final DateTimeFormatter FORMAT_JOUR =
            DateTimeFormatter.ofPattern("EEEE d MMMM", Locale.FRENCH); // "lundi 14 décembre"

    @Inject
    private RechercheMedecinService rechercheService;

    @Inject
    private CreneauService creneauService;

    // ----- Filters (all optional) -----
    private Integer specialiteId;
    private LocalDate date; // day of the slots, empty = today
    private String nom;

    private List<Resultat> resultats; // computed once per request

    // The "Prochain jour disponible" link gives the filters in the URL
    @PostConstruct
    public void lireUrl() {
        Map<String, String> url = FacesContext.getCurrentInstance().getExternalContext().getRequestParameterMap();
        try {
            if (url.containsKey("date")) {
                LocalDate jour = LocalDate.parse(url.get("date"));
                date = jour.isBefore(LocalDate.now()) ? null : jour;
            }
            if (url.containsKey("specialiteId")) {
                specialiteId = Integer.valueOf(url.get("specialiteId"));
            }
        } catch (DateTimeParseException | NumberFormatException e) {
            // Someone typed a wrong value in the URL: ignore it
        }
        nom = url.get("nom");
    }

    public LocalDate getJourAffiche() {
        return date == null ? LocalDate.now() : date;
    }

    public List<Resultat> getResultats() {
        if (resultats == null) {
            LocalDate jour = getJourAffiche();
            if (jour.isBefore(LocalDate.now())) {
                FacesContext.getCurrentInstance().addMessage(null, new FacesMessage(
                        FacesMessage.SEVERITY_ERROR, "La date ne peut pas être dans le passé", null));
                resultats = List.of();
            } else {
                resultats = new ArrayList<>();
                for (Medecin medecin : rechercheService.rechercher(specialiteId, nom)) {
                    resultats.add(resultat(medecin, jour));
                }
            }
        }
        return resultats;
    }

    private Resultat resultat(Medecin medecin, LocalDate jour) {
        List<Creneau> creneaux = creneauService.creneaux(medecin.getId(), jour);
        boolean aUnCreneauLibre = false;
        for (Creneau creneau : creneaux) {
            if (creneau.libre()) {
                aUnCreneauLibre = true;
            }
        }
        LocalDate prochain = null;
        if (!aUnCreneauLibre) {
            prochain = creneauService.prochainJourDisponible(medecin.getId(), jour);
        }
        return new Resultat(medecin, creneaux, prochain);
    }

    // "Rechercher" button. JSF may already have read the list BEFORE copying the form
    // values into the bean (because of ui:repeat), so we forget it and search again.
    public void rechercher() {
        resultats = null;
        getResultats();
    }

    // 2026-12-14 -> "lundi 14 décembre"
    public String formatJour(LocalDate jour) {
        return jour.format(FORMAT_JOUR);
    }

    public List<Specialite> getSpecialites() {
        return rechercheService.specialites();
    }

    public Integer getSpecialiteId() {
        return specialiteId;
    }

    public void setSpecialiteId(Integer specialiteId) {
        this.specialiteId = specialiteId;
    }

    public LocalDate getDate() {
        return date;
    }

    public void setDate(LocalDate date) {
        this.date = date;
    }

    public String getNom() {
        return nom;
    }

    public void setNom(String nom) {
        this.nom = nom;
    }
}
