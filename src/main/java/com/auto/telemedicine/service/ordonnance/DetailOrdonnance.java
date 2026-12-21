package com.auto.telemedicine.service.ordonnance;

import java.util.List;

// Everything about one prescription, ready for the page and the PDF.
// integre = the fingerprint computed now is the one saved at signature.
public record DetailOrdonnance(Long id, String numero, String patient, String medecin, String specialite,
                               String numeroOrdre, String dateEmission, String validite, boolean annulee,
                               boolean expiree, boolean integre, boolean annulable, String signature,
                               List<Ligne> lignes) {

    public record Ligne(String medicament, String posologie, short dureeJours, short quantite,
                        String instructions) {
    }
}
