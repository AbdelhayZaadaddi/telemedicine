package com.auto.telemedicine.entity;

import jakarta.persistence.*;

// One line of a prescription: a medicine and how to take it (table ligne_ordonnance).
@Entity
@Table(name = "ligne_ordonnance")
public class LigneOrdonnance {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "ordonnance_id", nullable = false)
    private Ordonnance ordonnance;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "medicament_id", nullable = false)
    private Medicament medicament;

    // Example: "1 comprimé 3 fois par jour"
    @Column(nullable = false, length = 200)
    private String posologie;

    // Short because the column is SMALLINT
    @Column(name = "duree_jours", nullable = false)
    private Short dureeJours;

    @Column(nullable = false)
    private Short quantite = 1;

    @Column(length = 255)
    private String instructions;

    public LigneOrdonnance() {
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public Ordonnance getOrdonnance() {
        return ordonnance;
    }

    public void setOrdonnance(Ordonnance ordonnance) {
        this.ordonnance = ordonnance;
    }

    public Medicament getMedicament() {
        return medicament;
    }

    public void setMedicament(Medicament medicament) {
        this.medicament = medicament;
    }

    public String getPosologie() {
        return posologie;
    }

    public void setPosologie(String posologie) {
        this.posologie = posologie;
    }

    public Short getDureeJours() {
        return dureeJours;
    }

    public void setDureeJours(Short dureeJours) {
        this.dureeJours = dureeJours;
    }

    public Short getQuantite() {
        return quantite;
    }

    public void setQuantite(Short quantite) {
        this.quantite = quantite;
    }

    public String getInstructions() {
        return instructions;
    }

    public void setInstructions(String instructions) {
        this.instructions = instructions;
    }
}
