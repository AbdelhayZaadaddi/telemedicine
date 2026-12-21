package com.auto.telemedicine.web.medecin;

import com.auto.telemedicine.entity.Medicament;
import com.auto.telemedicine.service.ordonnance.LigneDemandee;
import com.auto.telemedicine.service.ordonnance.OrdonnanceEmise;
import com.auto.telemedicine.service.ordonnance.OrdonnanceService;
import com.auto.telemedicine.service.ordonnance.PreparationOrdonnance;
import jakarta.annotation.PostConstruct;
import jakarta.faces.application.FacesMessage;
import jakarta.faces.context.FacesContext;
import jakarta.faces.view.ViewScoped;
import jakarta.inject.Inject;
import jakarta.inject.Named;
import java.io.Serializable;
import java.util.ArrayList;
import java.util.List;

// Page "Nouvelle ordonnance" (medecin/ordonnance.xhtml?rdv=..)
@Named
@ViewScoped // keeps the lines while the doctor types them
public class NouvelleOrdonnanceBean implements Serializable {

    @Inject
    private OrdonnanceService ordonnanceService;

    private Long rendezVousId;
    private String recherche;
    private Integer medicamentId;
    private final List<LigneSaisie> lignes = new ArrayList<>();

    @PostConstruct
    public void lireUrl() {
        try {
            rendezVousId = Long.valueOf(FacesContext.getCurrentInstance()
                    .getExternalContext().getRequestParameterMap().get("rdv"));
            ordonnanceService.preparer(rendezVousId);
        } catch (IllegalArgumentException e) {
            rendezVousId = null; // the page says there is nothing to prescribe
        }
    }

    // null if there is no consultation
    public PreparationOrdonnance getPreparation() {
        return rendezVousId == null ? null : ordonnanceService.preparer(rendezVousId);
    }

    public List<Medicament> getMedicaments() {
        return rendezVousId == null ? List.of() : ordonnanceService.medicaments(recherche);
    }

    public String libelle(Medicament m) {
        return OrdonnanceService.libelle(m);
    }

    // "Rechercher": the list is read again with the new text
    public void rechercher() {
    }

    public void ajouter() {
        for (Medicament m : ordonnanceService.medicaments("")) {
            if (m.getId().equals(medicamentId)) {
                lignes.add(new LigneSaisie(m.getId(), libelle(m)));
            }
        }
    }

    public void retirer(LigneSaisie ligne) {
        lignes.remove(ligne);
    }

    private OrdonnanceEmise emise; // set after signing

    public void signer() {
        FacesMessage message;
        try {
            List<LigneDemandee> demandees = new ArrayList<>();
            for (LigneSaisie l : lignes) {
                demandees.add(new LigneDemandee(l.getMedicamentId(), l.getPosologie(), l.getDureeJours(),
                        l.getQuantite(), l.getInstructions()));
            }
            emise = ordonnanceService.emettre(rendezVousId, demandees);
            lignes.clear();
            message = new FacesMessage(FacesMessage.SEVERITY_INFO,
                    "Ordonnance " + emise.numero() + " signée et émise.", null);
        } catch (IllegalArgumentException e) {
            message = new FacesMessage(FacesMessage.SEVERITY_ERROR, e.getMessage(), null);
        }
        FacesContext.getCurrentInstance().addMessage(null, message);
    }

    public OrdonnanceEmise getEmise() {
        return emise;
    }

    public List<LigneSaisie> getLignes() {
        return lignes;
    }

    public String getRecherche() {
        return recherche;
    }

    public void setRecherche(String recherche) {
        this.recherche = recherche;
    }

    public Integer getMedicamentId() {
        return medicamentId;
    }

    public void setMedicamentId(Integer medicamentId) {
        this.medicamentId = medicamentId;
    }
}
