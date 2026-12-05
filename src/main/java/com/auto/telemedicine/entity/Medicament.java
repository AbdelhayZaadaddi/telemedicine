package com.auto.telemedicine.entity;

import jakarta.persistence.*;

// A medicine from the catalogue (table medicament).
// Example: Paracétamol, Comprimé, 1 g.
@Entity
@Table(name = "medicament",
        uniqueConstraints = @UniqueConstraint(columnNames = {"denomination", "forme", "dosage"}))
public class Medicament {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY) // SERIAL: the database generates the id
    private Integer id;

    @Column(nullable = false, length = 150)
    private String denomination;

    @Column(length = 50)
    private String forme;

    @Column(length = 50)
    private String dosage;

    public Medicament() {
    }

    public Integer getId() {
        return id;
    }

    public void setId(Integer id) {
        this.id = id;
    }

    public String getDenomination() {
        return denomination;
    }

    public void setDenomination(String denomination) {
        this.denomination = denomination;
    }

    public String getForme() {
        return forme;
    }

    public void setForme(String forme) {
        this.forme = forme;
    }

    public String getDosage() {
        return dosage;
    }

    public void setDosage(String dosage) {
        this.dosage = dosage;
    }
}
