package com.auto.telemedicine.web.medecin;

import com.auto.telemedicine.entity.Disponibilite;
import com.auto.telemedicine.service.rendezvous.DisponibiliteService;
import jakarta.enterprise.context.RequestScoped;
import jakarta.faces.application.FacesMessage;
import jakarta.faces.context.FacesContext;
import jakarta.inject.Inject;
import jakarta.inject.Named;
import jakarta.validation.constraints.NotNull;
import java.time.LocalTime;
import java.util.List;

// Page "Mes disponibilités" (medecin/disponibilites.xhtml).
// The same form is used to add a slot (id = null) and to edit one (id = the slot's id).
@Named
@RequestScoped
public class DisponibilitesBean {

    private static final String[] NOMS_JOURS =
            {"", "Lundi", "Mardi", "Mercredi", "Jeudi", "Vendredi", "Samedi", "Dimanche"};

    @Inject
    private DisponibiliteService disponibiliteService;

    private List<Disponibilite> disponibilites; // loaded once per request, only when needed

    // ----- Form -----

    private Long id; // null = add, otherwise = edit this slot

    @NotNull(message = "Choisissez un jour")
    private Short jourSemaine;

    @NotNull(message = "L'heure de début est obligatoire")
    private LocalTime heureDebut;

    @NotNull(message = "L'heure de fin est obligatoire")
    private LocalTime heureFin;

    public List<Disponibilite> getDisponibilites() {
        if (disponibilites == null) {
            disponibilites = disponibiliteService.mesDisponibilites();
        }
        return disponibilites;
    }

    // "Enregistrer" button: add or edit
    public String enregistrer() {
        try {
            if (id == null) {
                disponibiliteService.ajouter(jourSemaine, heureDebut, heureFin);
                return succes("Disponibilité ajoutée.");
            }
            disponibiliteService.modifier(id, jourSemaine, heureDebut, heureFin);
            return succes("Disponibilité modifiée.");
        } catch (IllegalArgumentException e) {
            // A business rule is broken (end before start, overlap...): stay on the page
            FacesContext.getCurrentInstance().addMessage(null,
                    new FacesMessage(FacesMessage.SEVERITY_ERROR, e.getMessage(), null));
            return null;
        }
    }

    // "Modifier" button of a row: puts the slot in the form (the page is shown again, filled)
    public void modifier(Disponibilite disponibilite) {
        id = disponibilite.getId();
        jourSemaine = disponibilite.getJourSemaine();
        heureDebut = disponibilite.getHeureDebut();
        heureFin = disponibilite.getHeureFin();
    }

    // "Supprimer" button of a row
    public String supprimer(Long idASupprimer) {
        disponibiliteService.supprimer(idASupprimer);
        return succes("Disponibilité supprimée.");
    }

    // Shows a green message after reloading the page (Post / Redirect / Get)
    private String succes(String message) {
        FacesContext facesContext = FacesContext.getCurrentInstance();
        facesContext.getExternalContext().getFlash().setKeepMessages(true);
        facesContext.addMessage(null, new FacesMessage(FacesMessage.SEVERITY_INFO, message, null));
        return "/medecin/disponibilites?faces-redirect=true";
    }

    // ----- For the page -----

    // Values of the "Jour" list: 1 (lundi) to 7 (dimanche)
    public List<Short> getJours() {
        return List.of((short) 1, (short) 2, (short) 3, (short) 4, (short) 5, (short) 6, (short) 7);
    }

    // 1 -> "Lundi"
    public String nomJour(Short jour) {
        return NOMS_JOURS[jour];
    }

    public boolean isEnModification() {
        return id != null;
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public Short getJourSemaine() {
        return jourSemaine;
    }

    public void setJourSemaine(Short jourSemaine) {
        this.jourSemaine = jourSemaine;
    }

    public LocalTime getHeureDebut() {
        return heureDebut;
    }

    public void setHeureDebut(LocalTime heureDebut) {
        this.heureDebut = heureDebut;
    }

    public LocalTime getHeureFin() {
        return heureFin;
    }

    public void setHeureFin(LocalTime heureFin) {
        this.heureFin = heureFin;
    }
}
