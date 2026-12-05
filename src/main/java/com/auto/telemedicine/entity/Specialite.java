package com.auto.telemedicine.entity;

import jakarta.persistence.*;

// Medical specialty of a doctor (table specialite)
@Entity
@Table(name = "specialite")
public class Specialite {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY) // SERIAL: the database generates the id
    private Integer id;

    @Column(nullable = false, unique = true, length = 100)
    private String libelle;

    public Specialite() {
    }

    public Integer getId() {
        return id;
    }

    public void setId(Integer id) {
        this.id = id;
    }

    public String getLibelle() {
        return libelle;
    }

    public void setLibelle(String libelle) {
        this.libelle = libelle;
    }
}
