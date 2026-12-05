package com.auto.telemedicine.entity;

import jakarta.persistence.*;

import java.math.BigDecimal;

// Doctor-only data (table medecin). The id comes from Utilisateur.
@Entity
@Table(name = "medecin")
@PrimaryKeyJoinColumn(name = "utilisateur_id")
public class Medecin extends Utilisateur {

    @Column(name = "numero_ordre", nullable = false, unique = true, length = 30)
    private String numeroOrdre;

    // Many doctors can have the same specialty
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "specialite_id", nullable = false)
    private Specialite specialite;

    @Column(nullable = false, precision = 8, scale = 2)
    private BigDecimal tarif; // BigDecimal for money, never double

    @Column(columnDefinition = "TEXT")
    private String biographie;

    public Medecin() {
    }

    public String getNumeroOrdre() {
        return numeroOrdre;
    }

    public void setNumeroOrdre(String numeroOrdre) {
        this.numeroOrdre = numeroOrdre;
    }

    public Specialite getSpecialite() {
        return specialite;
    }

    public void setSpecialite(Specialite specialite) {
        this.specialite = specialite;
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
}
