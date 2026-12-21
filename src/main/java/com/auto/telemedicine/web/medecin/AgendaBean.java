package com.auto.telemedicine.web.medecin;

import com.auto.telemedicine.entity.RendezVous;
import com.auto.telemedicine.entity.enums.StatutAttente;
import com.auto.telemedicine.entity.enums.StatutRdv;
import com.auto.telemedicine.service.dossier.ConsultationService;
import com.auto.telemedicine.service.rendezvous.AgendaService;
import com.auto.telemedicine.service.rendezvous.LigneAgenda;
import com.auto.telemedicine.service.salleattente.LigneAttente;
import com.auto.telemedicine.web.commun.Statuts;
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
import java.util.List;
import java.util.Locale;

// Page "Agenda" of the doctor (medecin/agenda.xhtml)
@Named
@ViewScoped // remembers the day shown while the doctor stays on the page
public class AgendaBean implements Serializable {

    private static final DateTimeFormatter FORMAT =
            DateTimeFormatter.ofPattern("EEEE d MMMM yyyy", Locale.FRENCH);

    @Inject
    private AgendaService agendaService;

    @Inject
    private ConsultationService consultationService;

    private LocalDate jour;

    @PostConstruct
    public void aujourdhui() {
        jour = LocalDate.now();
    }

    public void precedent() {
        jour = jour.minusDays(1);
    }

    public void suivant() {
        jour = jour.plusDays(1);
    }

    public boolean confirmable(RendezVous r) {
        return r.getStatut() == StatutRdv.PLANIFIE;
    }

    public boolean absentPossible(RendezVous r) {
        return (r.getStatut() == StatutRdv.PLANIFIE || r.getStatut() == StatutRdv.CONFIRME)
                && !r.getDateHeure().isAfter(LocalDateTime.now());
    }

    // The patient is in the waiting room today
    public boolean appelable(RendezVous r) {
        return attenteAujourdhui(r) == StatutAttente.EN_ATTENTE;
    }

    public boolean enCours(RendezVous r) {
        return r.getStatut() == StatutRdv.EN_COURS;
    }

    public List<LigneAttente> getSalleAttente() {
        return agendaService.salleAttente();
    }

    // Status shown in the agenda: more precise than the appointment's while the patient waits
    public String libelleLigne(RendezVous r) {
        StatutAttente attente = attenteAujourdhui(r);
        if (attente == StatutAttente.EN_ATTENTE) {
            return "En salle d'attente";
        }
        return attente == StatutAttente.APPELE ? "Appelé" : libelle(r.getStatut());
    }

    public String classeLigne(RendezVous r) {
        StatutAttente attente = attenteAujourdhui(r);
        if (attente == StatutAttente.EN_ATTENTE) {
            return "badge-en-attente";
        }
        return attente == StatutAttente.APPELE ? "badge-appele" : classeBadge(r.getStatut());
    }

    private StatutAttente attenteAujourdhui(RendezVous r) {
        return r.getStatut() == StatutRdv.CONFIRME && r.getDateHeure().toLocalDate().equals(LocalDate.now())
                ? consultationService.statutAttente(r.getId())
                : null;
    }

    // A consultation exists once it has started
    public boolean avecCompteRendu(RendezVous r) {
        return r.getStatut() == StatutRdv.EN_COURS || r.getStatut() == StatutRdv.TERMINE;
    }

    public void appeler(Long id) {
        executer(() -> consultationService.appeler(id), "Patient appelé.");
    }

    public void terminer(Long id) {
        executer(() -> consultationService.terminer(id), "Consultation terminée.");
    }

    public void confirmer(Long id) {
        executer(() -> agendaService.confirmer(id), "Rendez-vous confirmé.");
    }

    public void marquerAbsent(Long id) {
        executer(() -> agendaService.marquerAbsent(id), "Patient marqué absent.");
    }

    // Runs an action and shows its result; the page stays on the same day
    private void executer(Runnable action, String succes) {
        FacesMessage message;
        try {
            action.run();
            message = new FacesMessage(FacesMessage.SEVERITY_INFO, succes, null);
        } catch (IllegalArgumentException e) {
            message = new FacesMessage(FacesMessage.SEVERITY_ERROR, e.getMessage(), null);
        }
        FacesContext.getCurrentInstance().addMessage(null, message);
    }

    public List<LigneAgenda> getLignes() {
        return agendaService.agenda(jour);
    }

    public long getNombreRendezVous() {
        long nombre = 0;
        for (LigneAgenda ligne : getLignes()) {
            if (ligne.rendezVous() != null) { // null = a free slot
                nombre++;
            }
        }
        return nombre;
    }

    public String getTitre() {
        return jour.format(FORMAT);
    }

    public String libelle(StatutRdv statut) {
        return Statuts.libelle(statut);
    }

    public String classeBadge(StatutRdv statut) {
        return Statuts.classeBadge(statut);
    }
}
