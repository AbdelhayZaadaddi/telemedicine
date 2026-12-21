package com.auto.telemedicine.web.commun;

import com.auto.telemedicine.entity.Patient;
import com.auto.telemedicine.entity.enums.Sexe;
import com.auto.telemedicine.service.utilisateur.InscriptionService;
import jakarta.enterprise.context.RequestScoped;
import jakarta.faces.application.FacesMessage;
import jakarta.faces.context.FacesContext;
import jakarta.inject.Inject;
import jakarta.inject.Named;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Past;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import java.time.LocalDate;

// Sign-up form (inscription.xhtml).
// The annotations (@NotBlank, @Email...) are Bean Validation rules:
// JSF checks them automatically before calling inscrire(), and shows the message under the field.
@Named
@RequestScoped
public class InscriptionBean {

    @Inject
    private InscriptionService inscriptionService;

    @NotBlank(message = "Le nom est obligatoire")
    @Size(max = 80, message = "80 caractères maximum")
    private String nom;

    @NotBlank(message = "Le prénom est obligatoire")
    @Size(max = 80, message = "80 caractères maximum")
    private String prenom;

    @NotBlank(message = "L'email est obligatoire")
    @Email(message = "Email invalide")
    @Size(max = 150, message = "150 caractères maximum")
    private String email;

    // Optional, but if filled: digits, spaces and + only (e.g. 0612345678 or +212 6 12 34 56 78)
    @Pattern(regexp = "^$|^[0-9 +]{8,20}$", message = "Numéro de téléphone invalide")
    private String telephone;

    @NotNull(message = "La date de naissance est obligatoire")
    @Past(message = "La date de naissance doit être dans le passé")
    private LocalDate dateNaissance;

    @NotNull(message = "Le sexe est obligatoire")
    private Sexe sexe;

    @Size(max = 255, message = "255 caractères maximum")
    private String adresse;

    @Size(max = 80, message = "80 caractères maximum")
    private String ville;

    @NotBlank(message = "Le mot de passe est obligatoire")
    @Size(min = 8, message = "8 caractères minimum")
    private String motDePasse;

    @NotBlank(message = "Confirmez le mot de passe")
    private String confirmation;

    public String inscrire() {
        FacesContext facesContext = FacesContext.getCurrentInstance();

        // Rule that involves 2 fields: checked here, not with an annotation
        if (!motDePasse.equals(confirmation)) {
            facesContext.addMessage("inscriptionForm:confirmation", new FacesMessage(FacesMessage.SEVERITY_ERROR,
                    "Les mots de passe ne correspondent pas", null));
            return null; // stay on the page
        }

        Patient patient = new Patient();
        patient.setNom(nom.trim());
        patient.setPrenom(prenom.trim());
        patient.setEmail(email);
        patient.setTelephone(telephone);
        patient.setDateNaissance(dateNaissance);
        patient.setSexe(sexe);
        patient.setAdresse(adresse);
        patient.setVille(ville);

        try {
            inscriptionService.inscrire(patient, motDePasse);
        } catch (IllegalArgumentException e) {
            // e.g. "Un compte existe déjà avec cet email"
            facesContext.addMessage("inscriptionForm:email", new FacesMessage(FacesMessage.SEVERITY_ERROR,
                    e.getMessage(), null));
            return null;
        }

        // Success: show a message on the login page (the Flash keeps it through the redirect)
        facesContext.getExternalContext().getFlash().setKeepMessages(true);
        facesContext.addMessage(null, new FacesMessage(FacesMessage.SEVERITY_INFO,
                "Votre compte a été créé. Vous pouvez vous connecter.", null));
        return "/login?faces-redirect=true";
    }

    public String getNom() {
        return nom;
    }

    public void setNom(String nom) {
        this.nom = nom;
    }

    public String getPrenom() {
        return prenom;
    }

    public void setPrenom(String prenom) {
        this.prenom = prenom;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public String getTelephone() {
        return telephone;
    }

    public void setTelephone(String telephone) {
        this.telephone = telephone;
    }

    public LocalDate getDateNaissance() {
        return dateNaissance;
    }

    public void setDateNaissance(LocalDate dateNaissance) {
        this.dateNaissance = dateNaissance;
    }

    public Sexe getSexe() {
        return sexe;
    }

    public void setSexe(Sexe sexe) {
        this.sexe = sexe;
    }

    public String getAdresse() {
        return adresse;
    }

    public void setAdresse(String adresse) {
        this.adresse = adresse;
    }

    public String getVille() {
        return ville;
    }

    public void setVille(String ville) {
        this.ville = ville;
    }

    public String getMotDePasse() {
        return motDePasse;
    }

    public void setMotDePasse(String motDePasse) {
        this.motDePasse = motDePasse;
    }

    public String getConfirmation() {
        return confirmation;
    }

    public void setConfirmation(String confirmation) {
        this.confirmation = confirmation;
    }
}
