package com.auto.telemedicine.service.ordonnance;

// What one line of a prescription must contain
public final class ReglesPrescription {

    private ReglesPrescription() {
    }

    // Throws IllegalArgumentException with a message for the doctor
    public static void verifier(String medicament, String posologie, Short dureeJours, Short quantite) {
        if (posologie == null || posologie.isBlank()) {
            throw new IllegalArgumentException(medicament + " : indiquez la posologie");
        }
        if (posologie.length() > 200) {
            throw new IllegalArgumentException(medicament + " : la posologie est trop longue");
        }
        if (dureeJours == null || dureeJours < 1 || dureeJours > 365) {
            throw new IllegalArgumentException(medicament + " : la durée doit être entre 1 et 365 jours");
        }
        if (quantite == null || quantite < 1 || quantite > 100) {
            throw new IllegalArgumentException(medicament + " : la quantité doit être entre 1 et 100");
        }
    }
}
