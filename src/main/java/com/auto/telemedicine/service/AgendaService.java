package com.auto.telemedicine.service;

import com.auto.telemedicine.entity.RendezVous;
import com.auto.telemedicine.repository.DisponibiliteRepository;
import com.auto.telemedicine.repository.RendezVousRepository;
import com.auto.telemedicine.repository.SalleAttenteRepository;
import com.auto.telemedicine.security.AccesRefuseException;
import com.auto.telemedicine.security.CurrentUser;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import jakarta.transaction.Transactional;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.time.temporal.ChronoUnit;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

// The day view of the logged-in doctor
@ApplicationScoped
@Transactional
public class AgendaService {

    @Inject
    private CurrentUser currentUser;

    @Inject
    private DisponibiliteRepository disponibiliteRepository;

    @Inject
    private RendezVousRepository rendezVousRepository;

    @Inject
    private SalleAttenteRepository salleAttenteRepository;

    // Patients waiting for the logged-in doctor today, first arrived first
    public List<LigneAttente> salleAttente() {
        currentUser.exigerMedecin();
        LocalDateTime maintenant = LocalDateTime.now();
        DateTimeFormatter heure = DateTimeFormatter.ofPattern("HH:mm");
        return salleAttenteRepository.findFile(currentUser.getId(), maintenant.toLocalDate()).stream()
                .map(s -> new LigneAttente(
                        s.getRendezVous().getId(),
                        s.getRendezVous().getPatient().getId(),
                        s.getRendezVous().getPatient().getPrenom(),
                        s.getRendezVous().getPatient().getNom(),
                        s.getHeureArrivee().format(heure),
                        ChronoUnit.MINUTES.between(s.getHeureArrivee(), maintenant)))
                .toList();
    }

    // Appointments of the day and the slots still free, ordered by time
    public List<LigneAgenda> agenda(LocalDate jour) {
        currentUser.exigerMedecin();
        Long medecinId = currentUser.getId();
        List<RendezVous> rendezVous = rendezVousRepository.findAgenda(medecinId, jour);

        List<LigneAgenda> lignes = new ArrayList<>();
        rendezVous.forEach(r -> lignes.add(new LigneAgenda(r.getDateHeure().toLocalTime(), r)));
        CalculCreneaux.calculer(disponibiliteRepository.findByMedecin(medecinId), rendezVous, jour, LocalDateTime.now())
                .stream()
                .filter(Creneau::libre)
                .forEach(c -> lignes.add(new LigneAgenda(c.heure(), null)));
        lignes.sort(Comparator.comparing(LigneAgenda::heure));
        return lignes;
    }

    public void confirmer(Long rendezVousId) {
        trouverLeMien(rendezVousId).confirmer();
    }

    // Only once the time of the appointment has passed
    public void marquerAbsent(Long rendezVousId) {
        RendezVous rdv = trouverLeMien(rendezVousId);
        if (rdv.getDateHeure().isAfter(LocalDateTime.now())) {
            throw new IllegalArgumentException("L'heure du rendez-vous n'est pas encore passée");
        }
        rdv.marquerAbsent();
    }

    // The appointment must exist and be one of the logged-in doctor
    private RendezVous trouverLeMien(Long rendezVousId) {
        currentUser.exigerMedecin();
        RendezVous rdv = rendezVousRepository.findById(rendezVousId);
        if (rdv == null) {
            throw new IllegalArgumentException("Rendez-vous introuvable");
        }
        if (!rdv.getMedecin().getId().equals(currentUser.getId())) {
            throw new AccesRefuseException("Ce rendez-vous n'est pas le vôtre");
        }
        return rdv;
    }
}
