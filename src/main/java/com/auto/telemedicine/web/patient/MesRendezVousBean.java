package com.auto.telemedicine.web.patient;

import com.auto.telemedicine.entity.RendezVous;
import com.auto.telemedicine.entity.enums.StatutRdv;
import com.auto.telemedicine.service.rendezvous.RendezVousService;
import com.auto.telemedicine.web.commun.Statuts;
import jakarta.enterprise.context.RequestScoped;
import jakarta.faces.application.FacesMessage;
import jakarta.faces.context.FacesContext;
import jakarta.inject.Inject;
import jakarta.inject.Named;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Locale;

// Page "Mes rendez-vous" (patient/rendez-vous.xhtml)
@Named
@RequestScoped
public class MesRendezVousBean {

    private static final DateTimeFormatter FORMAT =
            DateTimeFormatter.ofPattern("EEEE d MMMM yyyy 'à' HH:mm", Locale.FRENCH);

    @Inject
    private RendezVousService rendezVousService;

    private List<RendezVous> aVenir;
    private List<RendezVous> passes;

    // Upcoming = not finished, not cancelled and still in the future (nearest first).
    // Everything else is history (most recent first).
    private void charger() {
        if (aVenir != null) {
            return;
        }
        aVenir = new ArrayList<>();
        passes = new ArrayList<>();
        LocalDateTime maintenant = LocalDateTime.now();
        for (RendezVous r : rendezVousService.mesRendezVous()) {
            boolean actif = r.getStatut() == StatutRdv.PLANIFIE || (r.getStatut() == StatutRdv.CONFIRME || r.getStatut() == StatutRdv.EN_COURS)
                    || r.getStatut() == StatutRdv.EN_COURS;
            if (actif && r.getDateHeure().plusMinutes(r.getDureeMin()).isAfter(maintenant)) {
                aVenir.add(r);
            } else {
                passes.add(r);
            }
        }
        Collections.reverse(passes);
    }

    // "Annuler" button: only these two statuses can be cancelled
    public boolean annulable(RendezVous r) {
        return (r.getStatut() == StatutRdv.PLANIFIE || r.getStatut() == StatutRdv.CONFIRME)
                && r.getDateHeure().isAfter(LocalDateTime.now());
    }

    // The waiting room button: confirmed appointment of today
    public boolean jourJ(RendezVous r) {
        return r.getStatut() == StatutRdv.CONFIRME
                && r.getDateHeure().toLocalDate().equals(LocalDate.now());
    }

    public String annuler(Long id) {
        FacesContext context = FacesContext.getCurrentInstance();
        try {
            rendezVousService.annuler(id);
        } catch (IllegalArgumentException e) {
            context.addMessage(null, new FacesMessage(FacesMessage.SEVERITY_ERROR, e.getMessage(), null));
            return null;
        }
        context.getExternalContext().getFlash().setKeepMessages(true);
        context.addMessage(null, new FacesMessage(FacesMessage.SEVERITY_INFO, "Rendez-vous annulé.", null));
        return "/patient/rendez-vous?faces-redirect=true";
    }

    public List<RendezVous> getAVenir() {
        charger();
        return aVenir;
    }

    public List<RendezVous> getPasses() {
        charger();
        return passes;
    }

    public String format(LocalDateTime dateHeure) {
        return dateHeure.format(FORMAT);
    }

    public String libelle(StatutRdv statut) {
        return Statuts.libelle(statut);
    }

    public String classeBadge(StatutRdv statut) {
        return Statuts.classeBadge(statut);
    }
}
