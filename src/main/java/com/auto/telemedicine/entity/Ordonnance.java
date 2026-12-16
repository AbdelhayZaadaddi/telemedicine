package com.auto.telemedicine.entity;

import com.auto.telemedicine.entity.enums.StatutOrdonnance;
import jakarta.persistence.*;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

// A digital prescription written during a consultation (table ordonnance).
// It contains several lines (one per medicine).
@Entity
@Table(name = "ordonnance")
public class Ordonnance {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    // Example: ORD-2026-000001
    @Column(nullable = false, unique = true, length = 30)
    private String numero;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "consultation_id", nullable = false)
    private Consultation consultation;

    @Column(name = "date_emission", nullable = false)
    private LocalDate dateEmission = LocalDate.now();

    @Column(name = "date_validite", nullable = false)
    private LocalDate dateValidite;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private StatutOrdonnance statut = StatutOrdonnance.EMISE;

    // SHA-256 fingerprint of the signed content (to detect any change)
    @Column(name = "signature_hash", nullable = false, length = 128)
    private String signatureHash;

    // The lines of the prescription.
    // cascade ALL: saving or deleting the prescription also saves or deletes its lines.
    @OneToMany(mappedBy = "ordonnance", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<LigneOrdonnance> lignes = new ArrayList<>();

    public Ordonnance() {
    }

    // Adds a line and links it to this prescription (both sides of the relation)
    public void addLigne(LigneOrdonnance ligne) {
        ligne.setOrdonnance(this);
        lignes.add(ligne);
    }

    // A cancelled prescription stays in the history but is no longer valid
    public void annuler() {
        if (statut != StatutOrdonnance.EMISE) {
            throw new TransitionInvalideException("Cette ordonnance est déjà annulée");
        }
        statut = StatutOrdonnance.ANNULEE;
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getNumero() {
        return numero;
    }

    public void setNumero(String numero) {
        this.numero = numero;
    }

    public Consultation getConsultation() {
        return consultation;
    }

    public void setConsultation(Consultation consultation) {
        this.consultation = consultation;
    }

    public LocalDate getDateEmission() {
        return dateEmission;
    }

    public void setDateEmission(LocalDate dateEmission) {
        this.dateEmission = dateEmission;
    }

    public LocalDate getDateValidite() {
        return dateValidite;
    }

    public void setDateValidite(LocalDate dateValidite) {
        this.dateValidite = dateValidite;
    }

    public StatutOrdonnance getStatut() {
        return statut;
    }

    public void setStatut(StatutOrdonnance statut) {
        this.statut = statut;
    }

    public String getSignatureHash() {
        return signatureHash;
    }

    public void setSignatureHash(String signatureHash) {
        this.signatureHash = signatureHash;
    }

    public List<LigneOrdonnance> getLignes() {
        return lignes;
    }

    public void setLignes(List<LigneOrdonnance> lignes) {
        this.lignes = lignes;
    }
}
