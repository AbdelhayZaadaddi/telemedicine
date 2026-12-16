package com.auto.telemedicine.entity;

import com.auto.telemedicine.entity.enums.StatutRdv;
import jakarta.persistence.*;

import java.time.LocalDateTime;

// An appointment between a patient and a doctor (table rendez_vous).
// A doctor cannot have two appointments at the same date and time, except cancelled ones
// (unique index uq_rdv_medecin_creneau in db/telemedicine.sql).
@Entity
@Table(name = "rendez_vous")
public class RendezVous {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "patient_id", nullable = false)
    private Patient patient;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "medecin_id", nullable = false)
    private Medecin medecin;

    @Column(name = "date_heure", nullable = false)
    private LocalDateTime dateHeure;

    // Duration in minutes. Short because the column is SMALLINT.
    @Column(name = "duree_min", nullable = false)
    private Short dureeMin = 20;

    @Column(length = 255)
    private String motif;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private StatutRdv statut = StatutRdv.PLANIFIE;

    @Column(name = "lien_visio", length = 255)
    private String lienVisio;

    @Column(name = "date_creation", nullable = false)
    private LocalDateTime dateCreation = LocalDateTime.now();

    public RendezVous() {
    }

    // ----- Life cycle -----
    //   PLANIFIE -> CONFIRME -> EN_COURS -> TERMINE
    //   PLANIFIE or CONFIRME -> ANNULE or ABSENT
    // TERMINE, ANNULE and ABSENT are final. The status is changed only with these methods.

    public void confirmer() {
        changerStatut(StatutRdv.CONFIRME, "confirmer", StatutRdv.PLANIFIE);
    }

    public void demarrer() {
        changerStatut(StatutRdv.EN_COURS, "démarrer", StatutRdv.CONFIRME);
    }

    public void terminer() {
        changerStatut(StatutRdv.TERMINE, "terminer", StatutRdv.EN_COURS);
    }

    public void annuler() {
        changerStatut(StatutRdv.ANNULE, "annuler", StatutRdv.PLANIFIE, StatutRdv.CONFIRME);
    }

    public void marquerAbsent() {
        changerStatut(StatutRdv.ABSENT, "marquer absent", StatutRdv.PLANIFIE, StatutRdv.CONFIRME);
    }

    // Moves the appointment to another date: the doctor has to confirm it again
    public void reporter(LocalDateTime nouvelleDateHeure) {
        changerStatut(StatutRdv.PLANIFIE, "reporter", StatutRdv.PLANIFIE, StatutRdv.CONFIRME);
        dateHeure = nouvelleDateHeure;
    }

    private void changerStatut(StatutRdv nouveau, String action, StatutRdv... autorises) {
        for (StatutRdv autorise : autorises) {
            if (statut == autorise) {
                statut = nouveau;
                return;
            }
        }
        throw new TransitionInvalideException(
                "Impossible de " + action + " un rendez-vous au statut " + statut);
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public Patient getPatient() {
        return patient;
    }

    public void setPatient(Patient patient) {
        this.patient = patient;
    }

    public Medecin getMedecin() {
        return medecin;
    }

    public void setMedecin(Medecin medecin) {
        this.medecin = medecin;
    }

    public LocalDateTime getDateHeure() {
        return dateHeure;
    }

    public void setDateHeure(LocalDateTime dateHeure) {
        this.dateHeure = dateHeure;
    }

    public Short getDureeMin() {
        return dureeMin;
    }

    public void setDureeMin(Short dureeMin) {
        this.dureeMin = dureeMin;
    }

    public String getMotif() {
        return motif;
    }

    public void setMotif(String motif) {
        this.motif = motif;
    }

    public StatutRdv getStatut() {
        return statut;
    }

    public void setStatut(StatutRdv statut) {
        this.statut = statut;
    }

    public String getLienVisio() {
        return lienVisio;
    }

    public void setLienVisio(String lienVisio) {
        this.lienVisio = lienVisio;
    }

    public LocalDateTime getDateCreation() {
        return dateCreation;
    }

    public void setDateCreation(LocalDateTime dateCreation) {
        this.dateCreation = dateCreation;
    }
}
