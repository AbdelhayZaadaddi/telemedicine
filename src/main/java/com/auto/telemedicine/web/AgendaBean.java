package com.auto.telemedicine.web;

import com.auto.telemedicine.entity.enums.StatutRdv;
import com.auto.telemedicine.service.AgendaService;
import com.auto.telemedicine.service.LigneAgenda;
import jakarta.annotation.PostConstruct;
import jakarta.faces.view.ViewScoped;
import jakarta.inject.Inject;
import jakarta.inject.Named;

import java.io.Serializable;
import java.time.LocalDate;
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

    public List<LigneAgenda> getLignes() {
        return agendaService.agenda(jour);
    }

    public long getNombreRendezVous() {
        return getLignes().stream().filter(l -> l.rendezVous() != null).count();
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
