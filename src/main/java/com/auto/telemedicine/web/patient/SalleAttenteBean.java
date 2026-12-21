package com.auto.telemedicine.web.patient;

import com.auto.telemedicine.entity.RendezVous;
import com.auto.telemedicine.entity.enums.StatutAttente;
import com.auto.telemedicine.entity.enums.StatutRdv;
import com.auto.telemedicine.service.dossier.ConsultationService;
import com.auto.telemedicine.service.rendezvous.RendezVousService;
import com.auto.telemedicine.service.salleattente.EtatAttente;
import com.auto.telemedicine.service.salleattente.SalleAttenteService;
import jakarta.annotation.PostConstruct;
import jakarta.faces.application.FacesMessage;
import jakarta.faces.context.FacesContext;
import jakarta.faces.view.ViewScoped;
import jakarta.inject.Inject;
import jakarta.inject.Named;
import java.io.Serializable;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

// Page "Salle d'attente virtuelle" (patient/salle-attente.xhtml)
@Named
@ViewScoped // keeps the appointment's id while the patient waits on the page
public class SalleAttenteBean implements Serializable {

    private static final DateTimeFormatter HEURE = DateTimeFormatter.ofPattern("HH:mm");

    @Inject
    private SalleAttenteService salleAttenteService;

    @Inject
    private RendezVousService rendezVousService;

    @Inject
    private ConsultationService consultationService;

    private Long rendezVousId;

    // The appointment comes from the URL; from the menu, it is today's confirmed (or running) one
    @PostConstruct
    public void choisirRendezVous() {
        String parametre = FacesContext.getCurrentInstance()
                .getExternalContext().getRequestParameterMap().get("rdv");
        // Only among MY appointments: take the first one that matches
        for (RendezVous r : rendezVousService.mesRendezVous()) {
            if (parametre != null) {
                if (parametre.equals(String.valueOf(r.getId()))) {
                    rendezVousId = r.getId();
                    return;
                }
            } else if (estAttenduAujourdhui(r)) {
                rendezVousId = r.getId();
                return;
            }
        }
    }

    // Today's appointment that is running, or confirmed and not finished yet
    private boolean estAttenduAujourdhui(RendezVous r) {
        if (!r.getDateHeure().toLocalDate().equals(LocalDate.now())) {
            return false;
        }
        if (r.getStatut() == StatutRdv.EN_COURS) {
            return true;
        }
        LocalDateTime fin = r.getDateHeure().plusMinutes(r.getDureeMin());
        return r.getStatut() == StatutRdv.CONFIRME && fin.isAfter(LocalDateTime.now());
    }

    // null if there is no appointment to wait for
    public RendezVous getRendezVous() {
        for (RendezVous r : rendezVousService.mesRendezVous()) {
            if (r.getId().equals(rendezVousId)) {
                return r;
            }
        }
        return null;
    }

    // null if the patient has not joined
    public EtatAttente getEtat() {
        return rendezVousId == null ? null : salleAttenteService.etat(rendezVousId);
    }

    public boolean isPresent() {
        EtatAttente etat = getEtat();
        return etat != null && etat.statut() != StatutAttente.ABANDON && etat.statut() != StatutAttente.TERMINE;
    }

    // 1 = connected, 2 = waiting, 3 = called, 4 = in consultation (for the steps bar)
    public int getEtape() {
        EtatAttente etat = getEtat();
        if (etat == null) {
            return 1;
        }
        return switch (etat.statut()) {
            case EN_ATTENTE -> 2;
            case APPELE -> 3;
            case EN_CONSULTATION, TERMINE -> 4;
            case ABANDON -> 1;
        };
    }

    public String heure(LocalDateTime dateHeure) {
        return dateHeure.format(HEURE);
    }

    public boolean isTerminee() {
        EtatAttente etat = getEtat();
        return etat != null && etat.statut() == StatutAttente.TERMINE;
    }

    // Answers the doctor's call
    public void entrer() {
        executer(() -> consultationService.entrer(rendezVousId));
    }

    public void rejoindre() {
        executer(() -> salleAttenteService.rejoindre(rendezVousId));
    }

    public void quitter() {
        executer(() -> salleAttenteService.quitter(rendezVousId));
    }

    // "Actualiser" button: the page is simply drawn again
    public void actualiser() {
    }

    private void executer(Runnable action) {
        try {
            action.run();
        } catch (IllegalArgumentException e) {
            FacesContext.getCurrentInstance().addMessage(null,
                    new FacesMessage(FacesMessage.SEVERITY_ERROR, e.getMessage(), null));
        }
    }
}
