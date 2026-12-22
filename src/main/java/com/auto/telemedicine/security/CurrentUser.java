package com.auto.telemedicine.security;

import com.auto.telemedicine.entity.Utilisateur;
import com.auto.telemedicine.repository.utilisateur.UtilisateurRepository;
import jakarta.enterprise.context.RequestScoped;
import jakarta.inject.Inject;
import jakarta.inject.Named;
import jakarta.security.enterprise.SecurityContext;
import java.security.Principal;

// The logged-in user. Used by:
// - the pages:    #{currentUser.loggedIn}, #{currentUser.nomComplet}...
// - the services: to know WHO is asking (see the access rule below)
//
// ACCESS RULE (each user only sees their own data):
// a service never trusts a user id sent by the browser. It always uses
// currentUser.getId(), which comes from Jakarta Security (the login).
@Named("currentUser")
@RequestScoped
public class CurrentUser {

    @Inject
    private SecurityContext securityContext;

    @Inject
    private UtilisateurRepository utilisateurRepository;

    private Utilisateur utilisateur; // loaded once per request, only when needed
    private boolean charge;          // true once we have looked for the user

    // Logged in = the principal matches a user of our database.
    // (When nobody is logged in, the server can still give a principal named "anonymous":
    // no user has this email, so it does not count.)
    public boolean isLoggedIn() {
        return getUtilisateur() != null;
    }

    public boolean isPatient() {
        return securityContext.isCallerInRole("PATIENT");
    }

    public boolean isMedecin() {
        return securityContext.isCallerInRole("MEDECIN");
    }

    public boolean isAdmin() {
        return securityContext.isCallerInRole("ADMIN");
    }

    // The user from the database (the principal name is the email used to log in)
    public Utilisateur getUtilisateur() {
        if (!charge) {
            charge = true;
            Principal principal = securityContext.getCallerPrincipal();
            if (principal != null) {
                utilisateur = utilisateurRepository.findByEmail(principal.getName());
            }
        }
        return utilisateur;
    }

    // Id of the logged-in user. Throws AccesRefuseException if nobody is logged in.
    public Long getId() {
        Utilisateur u = getUtilisateur();
        if (u == null) {
            throw new AccesRefuseException("Vous devez être connecté");
        }
        if (!u.isActif()) {
            throw new AccesRefuseException("Ce compte est désactivé");
        }
        return u.getId();
    }

    // ----- Checks for the services: stop if the user does not have the right role -----

    public void exigerPatient() {
        if (!isPatient()) {
            throw new AccesRefuseException("Réservé aux patients");
        }
    }

    public void exigerMedecin() {
        if (!isMedecin()) {
            throw new AccesRefuseException("Réservé aux médecins");
        }
    }

    public void exigerAdmin() {
        if (!isAdmin()) {
            throw new AccesRefuseException("Réservé à l'administrateur");
        }
    }

    // ----- For the pages -----

    // "Yassine Idrissi"
    public String getNomComplet() {
        Utilisateur u = getUtilisateur();
        return u == null ? "" : u.getPrenom() + " " + u.getNom();
    }

    // "YI"
    public String getInitiales() {
        Utilisateur u = getUtilisateur();
        return u == null ? "?" : "" + u.getPrenom().charAt(0) + u.getNom().charAt(0);
    }

    // "Patient", "Médecin" or "Administrateur"
    public String getRoleLabel() {
        if (isAdmin()) {
            return "Administrateur";
        }
        if (isMedecin()) {
            return "Médecin";
        }
        return "Patient";
    }

    // Home page of the user's role, used by links in the pages
    public String getHomePage() {
        if (isAdmin()) {
            return "/admin/accueil.xhtml";
        }
        if (isMedecin()) {
            return "/medecin/accueil.xhtml";
        }
        return "/patient/accueil.xhtml";
    }
}
