package com.auto.telemedicine.service.utilisateur;

import com.auto.telemedicine.entity.Medecin;
import com.auto.telemedicine.entity.Patient;
import com.auto.telemedicine.entity.Utilisateur;
import com.auto.telemedicine.repository.utilisateur.UtilisateurRepository;
import com.auto.telemedicine.security.CurrentUser;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import jakarta.security.enterprise.identitystore.Pbkdf2PasswordHash;
import jakarta.transaction.Transactional;
import java.math.BigDecimal;

// "Mon profil": the logged-in user changes their own information and password.
//
// Access rule: no method takes a user id. They always work on the logged-in user
// (currentUser.getId()), so nobody can change someone else's profile.
@ApplicationScoped
@Transactional
public class ProfilService {

    @Inject
    private CurrentUser currentUser;

    @Inject
    private UtilisateurRepository utilisateurRepository;

    @Inject
    private Pbkdf2PasswordHash passwordHash;

    // adresse and ville are only used for a patient, tarif and biographie only for a doctor
    public void modifierInfos(String prenom, String nom, String telephone,
                              String adresse, String ville,
                              BigDecimal tarif, String biographie) {
        // Loaded inside the transaction: the changes are saved automatically at the end (no update() needed)
        Utilisateur utilisateur = utilisateurRepository.findById(currentUser.getId());

        utilisateur.setPrenom(prenom.trim());
        utilisateur.setNom(nom.trim());
        utilisateur.setTelephone(telephone);

        if (utilisateur instanceof Patient patient) {
            patient.setAdresse(adresse);
            patient.setVille(ville);
        }
        if (utilisateur instanceof Medecin medecin) {
            medecin.setTarif(tarif);
            medecin.setBiographie(biographie);
        }
    }

    public void changerMotDePasse(String ancienMotDePasse, String nouveauMotDePasse) {
        Utilisateur utilisateur = utilisateurRepository.findById(currentUser.getId());

        // The old password must be right (protects an open session left on a shared computer)
        if (!passwordHash.verify(ancienMotDePasse.toCharArray(), utilisateur.getMotDePasseHash())) {
            throw new IllegalArgumentException("Mot de passe actuel incorrect");
        }

        utilisateur.setMotDePasseHash(passwordHash.generate(nouveauMotDePasse.toCharArray()));
    }
}
