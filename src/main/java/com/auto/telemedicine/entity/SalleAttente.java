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

    // ----- Life cycle -----
    //   EN_ATTENTE -> APPELE -> EN_CONSULTATION -> TERMINE
    //   EN_ATTENTE or APPELE -> ABANDON -> EN_ATTENTE (the patient comes back)

    public void appeler() {
        changerStatut(StatutAttente.APPELE, "appeler", StatutAttente.EN_ATTENTE);
        heureAppel = LocalDateTime.now();
    }

    public void entrerEnConsultation() {
        changerStatut(StatutAttente.EN_CONSULTATION, "faire entrer", StatutAttente.APPELE);
    }

    public void terminer() {
        changerStatut(StatutAttente.TERMINE, "terminer", StatutAttente.EN_CONSULTATION);
    }

    public void abandonner() {
        changerStatut(StatutAttente.ABANDON, "quitter la salle d'attente pour", StatutAttente.EN_ATTENTE,
                StatutAttente.APPELE);
    }

    // Joining again after leaving: back to the end of the queue
    public void revenir() {
        changerStatut(StatutAttente.EN_ATTENTE, "faire revenir", StatutAttente.ABANDON);
        heureArrivee = LocalDateTime.now();
        heureAppel = null;
    }

    private void changerStatut(StatutAttente nouveau, String action, StatutAttente... autorises) {
        for (StatutAttente autorise : autorises) {
            if (statut == autorise) {
                statut = nouveau;
                return;
            }
        }
        throw new TransitionInvalideException("Impossible de " + action + " un patient au statut " + statut);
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
