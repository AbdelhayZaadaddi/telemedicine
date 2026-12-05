package com.auto.telemedicine.entity;

import com.auto.telemedicine.entity.enums.Sexe;
import jakarta.persistence.*;

import java.time.LocalDate;

// Patient-only data (table patient). The id comes from Utilisateur.
@Entity
@Table(name = "patient")
@PrimaryKeyJoinColumn(name = "utilisateur_id")
public class Patient extends Utilisateur {

    @Column(name = "date_naissance", nullable = false)
    private LocalDate dateNaissance;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private Sexe sexe;

    @Column(length = 255)
    private String adresse;

    @Column(length = 80)
    private String ville;

    public Patient() {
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
}
