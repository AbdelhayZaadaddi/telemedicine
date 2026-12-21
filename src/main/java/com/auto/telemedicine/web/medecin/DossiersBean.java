package com.auto.telemedicine.web.medecin;

import com.auto.telemedicine.entity.Patient;
import com.auto.telemedicine.service.dossier.DossierService;
import jakarta.enterprise.context.RequestScoped;
import jakarta.inject.Inject;
import jakarta.inject.Named;
import java.time.LocalDate;
import java.time.Period;
import java.time.format.DateTimeFormatter;
import java.util.List;

// Page "Dossiers patients" of the doctor (medecin/dossiers.xhtml)
@Named
@RequestScoped
public class DossiersBean {

    @Inject
    private DossierService dossierService;

    private String nom; // search field
    private List<Patient> patients; // computed once per request

    public List<Patient> getPatients() {
        if (patients == null) {
            patients = dossierService.mesPatients(nom);
        }
        return patients;
    }

    // "Rechercher" button: the list may have been read before the field was copied
    public void rechercher() {
        patients = null;
    }

    public int age(Patient p) {
        return Period.between(p.getDateNaissance(), LocalDate.now()).getYears();
    }

    public String date(LocalDate jour) {
        return jour.format(DateTimeFormatter.ofPattern("dd/MM/yyyy"));
    }

    public String getNom() {
        return nom;
    }

    public void setNom(String nom) {
        this.nom = nom;
    }
}
