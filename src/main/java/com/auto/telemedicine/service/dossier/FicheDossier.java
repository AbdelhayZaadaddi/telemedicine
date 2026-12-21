package com.auto.telemedicine.service.dossier;

import com.auto.telemedicine.entity.DossierMedical;
import com.auto.telemedicine.entity.Patient;
import java.util.List;

// Everything a medical record screen shows, read in one go.
// The dates are already formatted, ready for the page.
public record FicheDossier(Patient patient, int age, String dateNaissance, DossierMedical dossier,
                           List<ConsultationLigne> consultations, List<DocumentLigne> documents) {

    public record ConsultationLigne(Long rendezVousId, String date, String medecin, String diagnostic,
                                    String compteRendu, long dureeMin, boolean terminee,
                                    boolean modifiable) {
    }

    public record DocumentLigne(Long id, String nom, String type, String date) {
    }
}
