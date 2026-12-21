package com.auto.telemedicine.service.salleattente;

// One patient of the doctor's waiting room panel
public record LigneAttente(Long rendezVousId, Long patientId, String prenom, String nom, String arrivee, long attenteMinutes) {

    // "YI"
    public String initiales() {
        return "" + prenom.charAt(0) + nom.charAt(0);
    }
}
