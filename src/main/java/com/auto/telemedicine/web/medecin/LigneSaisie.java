package com.auto.telemedicine.web.medecin;

import java.io.Serializable;

// One line being typed on the "Nouvelle ordonnance" screen
public class LigneSaisie implements Serializable {

    private final Integer medicamentId;
    private final String medicament; // "Paracétamol 1 g (Comprimé)"
    private String posologie;
    private Short dureeJours = 5;
    private Short quantite = 1;
    private String instructions;

    public LigneSaisie(Integer medicamentId, String medicament) {
        this.medicamentId = medicamentId;
        this.medicament = medicament;
    }

    public Integer getMedicamentId() {
        return medicamentId;
    }

    public String getMedicament() {
        return medicament;
    }

    public String getPosologie() {
        return posologie;
    }

    public void setPosologie(String posologie) {
        this.posologie = posologie;
    }

    public Short getDureeJours() {
        return dureeJours;
    }

    public void setDureeJours(Short dureeJours) {
        this.dureeJours = dureeJours;
    }

    public Short getQuantite() {
        return quantite;
    }

    public void setQuantite(Short quantite) {
        this.quantite = quantite;
    }

    public String getInstructions() {
        return instructions;
    }

    public void setInstructions(String instructions) {
        this.instructions = instructions;
    }
}
