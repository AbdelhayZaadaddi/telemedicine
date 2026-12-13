package com.auto.telemedicine.web;

import com.auto.telemedicine.entity.Medecin;
import com.auto.telemedicine.entity.Specialite;
import com.auto.telemedicine.service.RechercheMedecinService;
import jakarta.enterprise.context.RequestScoped;
import jakarta.faces.application.FacesMessage;
import jakarta.faces.context.FacesContext;
import jakarta.inject.Inject;
import jakarta.inject.Named;

import java.time.LocalDate;
import java.util.List;

// Page "Prendre rendez-vous" (patient/rechercher.xhtml): find a doctor
@Named
@RequestScoped
public class RechercheMedecinBean {

    @Inject
    private RechercheMedecinService rechercheService;

    // ----- Filters (all optional) -----
    private Integer specialiteId;
    private LocalDate date;
    private String nom;

    private List<Medecin> medecins; // result, computed once per request

    // Before the first search the filters are empty: all the doctors are listed
    public List<Medecin> getMedecins() {
        if (medecins == null) {
            try {
                medecins = rechercheService.rechercher(specialiteId, date, nom);
            } catch (IllegalArgumentException e) {
                FacesContext.getCurrentInstance().addMessage(null,
                        new FacesMessage(FacesMessage.SEVERITY_ERROR, e.getMessage(), null));
                medecins = List.of();
            }
        }
        return medecins;
    }

    // "Rechercher" button. JSF may already have read the list BEFORE copying the form
    // values into the bean (because of ui:repeat), so we forget it and search again.
    public void rechercher() {
        medecins = null;
        getMedecins();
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
