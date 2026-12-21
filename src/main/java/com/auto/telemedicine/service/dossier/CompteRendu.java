package com.auto.telemedicine.service.dossier;

// What the report page shows about one consultation
public record CompteRendu(Long patientId, String patient, String date, String motif,
                          String diagnostic, String compteRendu) {
}
