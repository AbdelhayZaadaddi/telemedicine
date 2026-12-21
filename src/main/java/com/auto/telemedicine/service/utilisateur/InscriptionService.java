package com.auto.telemedicine.service.utilisateur;

import com.auto.telemedicine.entity.DossierMedical;
import com.auto.telemedicine.entity.Patient;
import com.auto.telemedicine.entity.enums.Role;
import com.auto.telemedicine.repository.dossier.DossierMedicalRepository;
import com.auto.telemedicine.repository.utilisateur.PatientRepository;
import com.auto.telemedicine.repository.utilisateur.UtilisateurRepository;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import jakarta.security.enterprise.identitystore.Pbkdf2PasswordHash;
import jakarta.transaction.Transactional;

// Sign-up of a new patient.
// @Transactional: everything below happens in ONE transaction.
// If something fails (exception), nothing is saved: no patient without a medical record.
@ApplicationScoped
@Transactional
public class InscriptionService {

    @Inject
    private UtilisateurRepository utilisateurRepository;

    @Inject
    private PatientRepository patientRepository;

    @Inject
    private DossierMedicalRepository dossierMedicalRepository;

    // Same hashing as the login check (see security/SecurityConfig)
    @Inject
    private Pbkdf2PasswordHash passwordHash;

    // Creates the patient and their empty medical record.
    // The patient must have nom, prenom, email, dateNaissance and sexe filled.
    public Patient inscrire(Patient patient, String motDePasse) {
        String email = patient.getEmail().trim().toLowerCase();

        // 1. The email is the login: it must be unique
        if (utilisateurRepository.findByEmail(email) != null) {
            throw new IllegalArgumentException("Un compte existe déjà avec cet email");
        }

        // 2. Never store the password itself, only its PBKDF2 hash
        patient.setEmail(email);
        patient.setMotDePasseHash(passwordHash.generate(motDePasse.toCharArray()));
        patient.setRole(Role.PATIENT);
        patient.setActif(true);

        // 3. Save the patient (rows in utilisateur + patient)
        patientRepository.create(patient);

        // 4. Create their empty medical record
        DossierMedical dossier = new DossierMedical();
        dossier.setPatient(patient);
        dossierMedicalRepository.create(dossier);

        return patient;
    }
}
