package com.auto.telemedicine.web.commun;

import com.auto.telemedicine.entity.Medecin;
import com.auto.telemedicine.entity.Patient;
import com.auto.telemedicine.entity.Utilisateur;
import com.auto.telemedicine.security.CurrentUser;
import com.auto.telemedicine.service.utilisateur.ProfilService;
import jakarta.annotation.PostConstruct;
import jakarta.enterprise.context.RequestScoped;
import jakarta.faces.application.FacesMessage;
import jakarta.faces.context.FacesContext;
import jakarta.inject.Inject;
import jakarta.inject.Named;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Digits;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import java.math.BigDecimal;

// "Mon profil" page (compte/profil.xhtml): 2 forms, one for the information, one for the password.
@Named
@RequestScoped
public class ProfilBean {

    @Inject
    private CurrentUser currentUser;

    @Inject
    private ProfilService profilService;

    // ----- Form 1: information -----

    @NotBlank(message = "Le prénom est obligatoire")
    @Size(max = 80, message = "80 caractères maximum")
    private String prenom;

    @NotBlank(message = "Le nom est obligatoire")
    @Size(max = 80, message = "80 caractères maximum")
    private String nom;

    @Pattern(regexp = "^$|^[0-9 +]{8,20}$", message = "Numéro de téléphone invalide")
    private String telephone;

    @Size(max = 255, message = "255 caractères maximum")
    private String adresse;

    @Size(max = 80, message = "80 caractères maximum")
    private String ville;

    // Doctor only: consultation fee in MAD (column NUMERIC(8,2), must be >= 0)
    @DecimalMin(value = "0", message = "Le tarif ne peut pas être négatif")
    @Digits(integer = 6, fraction = 2, message = "Tarif invalide (ex : 150.00)")
    private BigDecimal tarif;

    @Size(max = 2000, message = "2000 caractères maximum")
    private String biographie;

    // ----- Form 2: password -----

    @NotBlank(message = "Saisissez votre mot de passe actuel")
    private String ancienMotDePasse;

    @NotBlank(message = "Le nouveau mot de passe est obligatoire")
    @Size(min = 8, message = "8 caractères minimum")
    private String nouveauMotDePasse;

    @NotBlank(message = "Confirmez le nouveau mot de passe")
    private String confirmation;

    // Fills the information form with the current values.
    // When a form is submitted, JSF then replaces them with what the user typed.
    @PostConstruct
    public void init() {
        Utilisateur u = currentUser.getUtilisateur();
        prenom = u.getPrenom();
        nom = u.getNom();
        telephone = u.getTelephone();
        if (u instanceof Patient patient) {
            adresse = patient.getAdresse();
            ville = patient.getVille();
        }
        if (u instanceof Medecin medecin) {
            tarif = medecin.getTarif();
            biographie = medecin.getBiographie();
        }
    }

    public String enregistrerInfos() {
        profilService.modifierInfos(prenom, nom, telephone, adresse, ville, tarif, biographie);
        return succes("Vos informations ont été enregistrées.");
    }

    public String changerMotDePasse() {
        FacesContext facesContext = FacesContext.getCurrentInstance();

        if (!nouveauMotDePasse.equals(confirmation)) {
            facesContext.addMessage("motDePasseForm:confirmation", new FacesMessage(FacesMessage.SEVERITY_ERROR,
                    "Les mots de passe ne correspondent pas", null));
            return null;
        }

        try {
            profilService.changerMotDePasse(ancienMotDePasse, nouveauMotDePasse);
        } catch (IllegalArgumentException e) {
            // "Mot de passe actuel incorrect"
            facesContext.addMessage("motDePasseForm:ancien", new FacesMessage(FacesMessage.SEVERITY_ERROR,
                    e.getMessage(), null));
            return null;
        }
        return succes("Votre mot de passe a été modifié.");
    }

    // Shows a green message after reloading the page (Post / Redirect / Get)
    private String succes(String message) {
        FacesContext facesContext = FacesContext.getCurrentInstance();
        facesContext.getExternalContext().getFlash().setKeepMessages(true);
        facesContext.addMessage(null, new FacesMessage(FacesMessage.SEVERITY_INFO, message, null));
        return "/compte/profil?faces-redirect=true";
    }

    // Read-only information shown on the page
    public Utilisateur getUtilisateur() {
        return currentUser.getUtilisateur();
    }

    public String getPrenom() {
        return prenom;
    }

    public void setPrenom(String prenom) {
        this.prenom = prenom;
    }

    public String getNom() {
        return nom;
    }

    public void setNom(String nom) {
        this.nom = nom;
    }

    public String getTelephone() {
        return telephone;
    }

    public void setTelephone(String telephone) {
        this.telephone = telephone;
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

    public BigDecimal getTarif() {
        return tarif;
    }

    public void setTarif(BigDecimal tarif) {
        this.tarif = tarif;
    }

    public String getBiographie() {
        return biographie;
    }

    public void setBiographie(String biographie) {
        this.biographie = biographie;
    }

    public String getAncienMotDePasse() {
        return ancienMotDePasse;
    }

    public void setAncienMotDePasse(String ancienMotDePasse) {
        this.ancienMotDePasse = ancienMotDePasse;
    }

    public String getNouveauMotDePasse() {
        return nouveauMotDePasse;
    }

    public void setNouveauMotDePasse(String nouveauMotDePasse) {
        this.nouveauMotDePasse = nouveauMotDePasse;
    }

    public String getConfirmation() {
        return confirmation;
    }

    public void setConfirmation(String confirmation) {
        this.confirmation = confirmation;
    }
}
