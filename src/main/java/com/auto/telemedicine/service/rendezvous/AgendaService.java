package com.auto.telemedicine.service.rendezvous;

import com.auto.telemedicine.entity.Patient;
import com.auto.telemedicine.entity.RendezVous;
import com.auto.telemedicine.entity.SalleAttente;
import com.auto.telemedicine.repository.rendezvous.DisponibiliteRepository;
import com.auto.telemedicine.repository.rendezvous.RendezVousRepository;
import com.auto.telemedicine.repository.rendezvous.SalleAttenteRepository;
import com.auto.telemedicine.security.AccesRefuseException;
import com.auto.telemedicine.security.CurrentUser;
import com.auto.telemedicine.service.salleattente.LigneAttente;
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
        List<LigneAttente> file = new ArrayList<>();
        for (SalleAttente s : salleAttenteRepository.findFile(currentUser.getId(), maintenant.toLocalDate())) {
            Patient patient = s.getRendezVous().getPatient();
            long minutes = ChronoUnit.MINUTES.between(s.getHeureArrivee(), maintenant);
            file.add(new LigneAttente(s.getRendezVous().getId(), patient.getId(), patient.getPrenom(),
                    patient.getNom(), s.getHeureArrivee().format(heure), minutes));
        }
        return file;
    }

    // Appointments of the day and the slots still free, ordered by time
    public List<LigneAgenda> agenda(LocalDate jour) {
        currentUser.exigerMedecin();
        Long medecinId = currentUser.getId();
        List<RendezVous> rendezVous = rendezVousRepository.findAgenda(medecinId, jour);

        List<LigneAgenda> lignes = new ArrayList<>();
        for (RendezVous r : rendezVous) {
            lignes.add(new LigneAgenda(r.getDateHeure().toLocalTime(), r));
        }
        List<Creneau> creneaux = CalculCreneaux.calculer(
                disponibiliteRepository.findByMedecin(medecinId), rendezVous, jour, LocalDateTime.now());
        for (Creneau creneau : creneaux) {
            if (creneau.libre()) {
                lignes.add(new LigneAgenda(creneau.heure(), null)); // null = free slot
            }
        }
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
