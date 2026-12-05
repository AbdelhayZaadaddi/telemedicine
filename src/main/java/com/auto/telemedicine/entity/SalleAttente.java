package com.auto.telemedicine.entity;

import com.auto.telemedicine.entity.enums.StatutAttente;
import jakarta.persistence.*;

import java.time.LocalDateTime;

// A patient waiting in the virtual waiting room (table salle_attente).
// There is at most one entry per appointment.
@Entity
@Table(name = "salle_attente")
public class SalleAttente {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    // One appointment = one waiting room entry
    @OneToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "rendez_vous_id", nullable = false, unique = true)
    private RendezVous rendezVous;

    @Column(name = "heure_arrivee", nullable = false)
    private LocalDateTime heureArrivee = LocalDateTime.now();

    // Empty until the doctor calls the patient
    @Column(name = "heure_appel")
    private LocalDateTime heureAppel;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private StatutAttente statut = StatutAttente.EN_ATTENTE;

    public SalleAttente() {
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public RendezVous getRendezVous() {
        return rendezVous;
    }

    public void setRendezVous(RendezVous rendezVous) {
        this.rendezVous = rendezVous;
    }

    public LocalDateTime getHeureArrivee() {
        return heureArrivee;
    }

    public void setHeureArrivee(LocalDateTime heureArrivee) {
        this.heureArrivee = heureArrivee;
    }

    public LocalDateTime getHeureAppel() {
        return heureAppel;
    }

    public void setHeureAppel(LocalDateTime heureAppel) {
        this.heureAppel = heureAppel;
    }

    public StatutAttente getStatut() {
        return statut;
    }

    public void setStatut(StatutAttente statut) {
        this.statut = statut;
    }
}
