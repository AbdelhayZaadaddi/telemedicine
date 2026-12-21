package com.auto.telemedicine.service.dossier;

import com.auto.telemedicine.entity.Consultation;
import com.auto.telemedicine.entity.DocumentMedical;
import com.auto.telemedicine.entity.DossierMedical;
import com.auto.telemedicine.entity.Medecin;
import com.auto.telemedicine.entity.Patient;
import com.auto.telemedicine.repository.dossier.ConsultationRepository;
import com.auto.telemedicine.repository.dossier.DocumentMedicalRepository;
import com.auto.telemedicine.repository.dossier.DossierMedicalRepository;
import com.auto.telemedicine.repository.rendezvous.RendezVousRepository;
import com.auto.telemedicine.repository.utilisateur.PatientRepository;
import com.auto.telemedicine.security.AccesRefuseException;
import com.auto.telemedicine.security.CurrentUser;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import jakarta.transaction.Transactional;
import java.time.Duration;
import java.time.LocalDate;
import java.time.Period;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;

// Medical records
@ApplicationScoped
@Transactional
public class DossierService {

    public static final List<String> GROUPES_SANGUINS =
            List.of("A+", "A-", "B+", "B-", "AB+", "AB-", "O+", "O-");

    @Inject
    private CurrentUser currentUser;

    @Inject
    private RendezVousRepository rendezVousRepository;

    @Inject
    private PatientRepository patientRepository;

    @Inject
    private DossierMedicalRepository dossierMedicalRepository;

    @Inject
    private ConsultationRepository consultationRepository;

    @Inject
    private DocumentMedicalRepository documentMedicalRepository;

    // Doctor: completes the medical information of one of their patients
    public void modifierInfos(Long patientId, String groupeSanguin, String antecedents, String allergies,
                              String traitements) {
        Patient patient = monPatient(patientId);
        if (vide(groupeSanguin) != null && !GROUPES_SANGUINS.contains(groupeSanguin)) {
            throw new IllegalArgumentException("Groupe sanguin inconnu");
        }
        DossierMedical dossier = dossierMedicalRepository.findByPatient(patientId);
        if (dossier == null) {
            dossier = new DossierMedical();
            dossier.setPatient(patient);
            dossierMedicalRepository.create(dossier);
        }
        dossier.setGroupeSanguin(vide(groupeSanguin));
        dossier.setAntecedents(vide(antecedents));
        dossier.setAllergies(vide(allergies));
        dossier.setTraitementsEnCours(vide(traitements));
    }

    // Empty fields are stored as NULL
    private static String vide(String texte) {
        return texte == null || texte.isBlank() ? null : texte.trim();
    }

    // A doctor only works on patients who have an appointment with them
    private Patient monPatient(Long patientId) {
        currentUser.exigerMedecin();
        if (patientId == null || !rendezVousRepository.existeEntre(currentUser.getId(), patientId)) {
            throw new AccesRefuseException("Ce patient n'est pas suivi par vous");
        }
        return patientRepository.findById(patientId);
    }

    // Patient: their own record (read only). No id from the browser.
    public FicheDossier monDossier() {
        currentUser.exigerPatient();
        return fiche(patientRepository.findById(currentUser.getId()));
    }

    // Doctor: the record of one of their patients
    public FicheDossier dossierDe(Long patientId) {
        return fiche(monPatient(patientId));
    }

    private FicheDossier fiche(Patient patient) {
        DateTimeFormatter jour = DateTimeFormatter.ofPattern("dd/MM/yyyy");
        DossierMedical dossier = dossierMedicalRepository.findByPatient(patient.getId());
        List<FicheDossier.ConsultationLigne> consultations = new ArrayList<>();
        List<FicheDossier.DocumentLigne> documents = new ArrayList<>();
        if (dossier != null) {
            for (Consultation c : consultationRepository.findByDossier(dossier.getId())) {
                Medecin medecin = c.getRendezVous().getMedecin();
                long minutes = 0;
                if (c.getFin() != null) {
                    minutes = Duration.between(c.getDebut(), c.getFin()).toMinutes();
                }
                // Only the doctor who held the consultation can change its report
                boolean modifiable = currentUser.isMedecin() && medecin.getId().equals(currentUser.getId());
                consultations.add(new FicheDossier.ConsultationLigne(c.getRendezVous().getId(),
                        c.getDebut().format(jour), "Dr " + medecin.getPrenom() + " " + medecin.getNom(),
                        c.getDiagnostic(), c.getCompteRendu(), minutes, c.getFin() != null, modifiable));
            }
            for (DocumentMedical d : documentMedicalRepository.findByDossier(dossier.getId())) {
                documents.add(new FicheDossier.DocumentLigne(d.getId(), d.getNomFichier(), d.getType().name(),
                        d.getDateAjout().format(jour)));
            }
        }
        return new FicheDossier(patient, Period.between(patient.getDateNaissance(), LocalDate.now()).getYears(),
                patient.getDateNaissance().format(jour), dossier, consultations, documents);
    }

    // The patients of the logged-in doctor, optionally filtered by name
    public List<Patient> mesPatients(String nom) {
        currentUser.exigerMedecin();
        return rendezVousRepository.findPatientsDuMedecin(currentUser.getId(), nom == null ? "" : nom.trim());
    }
}
