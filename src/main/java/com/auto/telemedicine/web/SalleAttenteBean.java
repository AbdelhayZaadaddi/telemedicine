package com.auto.telemedicine.web;

import com.auto.telemedicine.entity.RendezVous;
import com.auto.telemedicine.entity.enums.StatutAttente;
import com.auto.telemedicine.entity.enums.StatutRdv;
import com.auto.telemedicine.service.ConsultationService;
import com.auto.telemedicine.service.EtatAttente;
import com.auto.telemedicine.service.RendezVousService;
import com.auto.telemedicine.service.SalleAttenteService;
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
        LocalDateTime maintenant = LocalDateTime.now();
        rendezVousId = rendezVousService.mesRendezVous().stream()
                .filter(r -> parametre != null
                        ? parametre.equals(String.valueOf(r.getId())) // only among MY appointments
                        : r.getDateHeure().toLocalDate().equals(LocalDate.now())
                                && (r.getStatut() == StatutRdv.EN_COURS || r.getStatut() == StatutRdv.CONFIRME
                                        && r.getDateHeure().plusMinutes(r.getDureeMin()).isAfter(maintenant)))
                .map(RendezVous::getId)
                .findFirst()
                .orElse(null);
    }

    // null if there is no appointment to wait for
    public RendezVous getRendezVous() {
        return rendezVousService.mesRendezVous().stream()
                .filter(r -> r.getId().equals(rendezVousId))
                .findFirst()
                .orElse(null);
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
