package com.auto.telemedicine.web;

import com.auto.telemedicine.entity.Utilisateur;
import com.auto.telemedicine.repository.UtilisateurRepository;
import jakarta.enterprise.context.RequestScoped;
import jakarta.inject.Inject;
import jakarta.inject.Named;
import jakarta.security.enterprise.SecurityContext;

import java.security.Principal;

// The logged-in user, for the pages: #{currentUser.loggedIn}, #{currentUser.nomComplet}...
@Named("currentUser")
@RequestScoped
public class CurrentUserBean {

    @Inject
    private SecurityContext securityContext;

    @Inject
    private UtilisateurRepository utilisateurRepository;

    private Utilisateur utilisateur; // loaded once per request, only when needed

    public boolean isLoggedIn() {
        return securityContext.getCallerPrincipal() != null;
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
        if (utilisateur == null && isLoggedIn()) {
            Principal principal = securityContext.getCallerPrincipal();
            utilisateur = utilisateurRepository.findByEmail(principal.getName());
        }
        return utilisateur;
    }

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
