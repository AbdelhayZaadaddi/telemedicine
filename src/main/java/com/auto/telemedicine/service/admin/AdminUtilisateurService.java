package com.auto.telemedicine.service.admin;

import com.auto.telemedicine.entity.Medecin;
import com.auto.telemedicine.entity.Specialite;
import com.auto.telemedicine.entity.Utilisateur;
import com.auto.telemedicine.entity.enums.Role;
import com.auto.telemedicine.repository.utilisateur.MedecinRepository;
import com.auto.telemedicine.repository.utilisateur.SpecialiteRepository;
import com.auto.telemedicine.repository.utilisateur.UtilisateurRepository;
import com.auto.telemedicine.security.CurrentUser;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import jakarta.security.enterprise.identitystore.Pbkdf2PasswordHash;
import jakarta.transaction.Transactional;
import java.math.BigDecimal;
import java.util.List;

// User accounts, managed by the administrator
@ApplicationScoped
@Transactional
public class AdminUtilisateurService {

    public static final int MOT_DE_PASSE_MIN = 8;

    @Inject
    private CurrentUser currentUser;

    @Inject
    private UtilisateurRepository utilisateurRepository;

    @Inject
    private MedecinRepository medecinRepository;

    @Inject
    private SpecialiteRepository specialiteRepository;

    @Inject
    private Pbkdf2PasswordHash passwordHash;

    public List<Utilisateur> rechercher(Role role, String texte) {
        currentUser.exigerAdmin();
        return utilisateurRepository.rechercher(role, texte == null ? "" : texte.trim());
    }

    public List<Specialite> specialites() {
        currentUser.exigerAdmin();
        return specialiteRepository.findAllTriees();
    }

    // Doctors cannot sign up themselves: the administrator creates their account.
    // medecin must have nom, prenom, email, numeroOrdre and tarif filled.
    public void creerMedecin(Medecin medecin, Integer specialiteId, String motDePasse) {
        currentUser.exigerAdmin();
        String email = obligatoire(medecin.getEmail(), 150, "L'email").toLowerCase();
        if (!email.matches("[^@\\s]+@[^@\\s]+\\.[^@\\s]+")) {
            throw new IllegalArgumentException("Email invalide");
        }
        if (utilisateurRepository.findByEmail(email) != null) {
            throw new IllegalArgumentException("Un compte existe déjà avec cet email");
        }
        medecin.setPrenom(obligatoire(medecin.getPrenom(), 80, "Le prénom"));
        medecin.setNom(obligatoire(medecin.getNom(), 80, "Le nom"));
        medecin.setNumeroOrdre(obligatoire(medecin.getNumeroOrdre(), 30, "Le numéro d'ordre"));
        if (medecinRepository.existeNumeroOrdre(medecin.getNumeroOrdre())) {
            throw new IllegalArgumentException("Ce numéro d'ordre est déjà utilisé");
        }
        Specialite specialite = specialiteId == null ? null : specialiteRepository.findById(specialiteId);
        if (specialite == null) {
            throw new IllegalArgumentException("Choisissez une spécialité");
        }
        BigDecimal tarif = medecin.getTarif();
        if (tarif == null || tarif.signum() < 0 || tarif.compareTo(new BigDecimal("999999.99")) > 0) {
            throw new IllegalArgumentException("Tarif invalide");
        }
        medecin.setEmail(email);
        medecin.setSpecialite(specialite);
        medecin.setMotDePasseHash(hacher(motDePasse));
        medecin.setRole(Role.MEDECIN);
        medecin.setActif(true);
        medecinRepository.create(medecin);
    }

    // A deactivated account cannot log in. An administrator cannot lock themselves out.
    public void changerActivation(Long utilisateurId) {
        currentUser.exigerAdmin();
        if (currentUser.getId().equals(utilisateurId)) {
            throw new IllegalArgumentException("Vous ne pouvez pas désactiver votre propre compte");
        }
        Utilisateur utilisateur = trouver(utilisateurId);
        utilisateur.setActif(!utilisateur.isActif());
    }

    public void reinitialiserMotDePasse(Long utilisateurId, String motDePasse) {
        currentUser.exigerAdmin();
        trouver(utilisateurId).setMotDePasseHash(hacher(motDePasse));
    }

    private String hacher(String motDePasse) {
        if (motDePasse == null || motDePasse.length() < MOT_DE_PASSE_MIN) {
            throw new IllegalArgumentException("Mot de passe : " + MOT_DE_PASSE_MIN + " caractères minimum");
        }
        return passwordHash.generate(motDePasse.toCharArray());
    }

    private Utilisateur trouver(Long id) {
        Utilisateur utilisateur = id == null ? null : utilisateurRepository.findById(id);
        if (utilisateur == null) {
            throw new IllegalArgumentException("Utilisateur introuvable");
        }
        return utilisateur;
    }

    private static String obligatoire(String valeur, int max, String champ) {
        if (valeur == null || valeur.isBlank()) {
            throw new IllegalArgumentException(champ + " est obligatoire");
        }
        if (valeur.trim().length() > max) {
            throw new IllegalArgumentException(champ + " est trop long");
        }
        return valeur.trim();
    }
}
