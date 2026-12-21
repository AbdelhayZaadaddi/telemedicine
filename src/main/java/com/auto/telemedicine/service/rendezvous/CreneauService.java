package com.auto.telemedicine.service.rendezvous;

import com.auto.telemedicine.repository.rendezvous.DisponibiliteRepository;
import com.auto.telemedicine.repository.rendezvous.RendezVousRepository;
import com.auto.telemedicine.security.CurrentUser;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import jakarta.transaction.Transactional;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

// Reads what is needed in the database, then lets CalculCreneaux do the calculation
@ApplicationScoped
@Transactional
public class CreneauService {

    // How far "next available day" looks
    private static final int JOURS_MAX = 60;

    @Inject
    private CurrentUser currentUser;

    @Inject
    private DisponibiliteRepository disponibiliteRepository;

    @Inject
    private RendezVousRepository rendezVousRepository;

    // All the slots (free and taken) of a doctor on a date
    public List<Creneau> creneaux(Long medecinId, LocalDate date) {
        currentUser.exigerPatient();
        return CalculCreneaux.calculer(
                disponibiliteRepository.findByMedecin(medecinId),
                rendezVousRepository.findByMedecinEtJour(medecinId, date),
                date, LocalDateTime.now());
    }

    // First day after "date" with at least one free slot, or null
    public LocalDate prochainJourDisponible(Long medecinId, LocalDate date) {
        for (int i = 1; i <= JOURS_MAX; i++) {
            LocalDate jour = date.plusDays(i);
            for (Creneau creneau : creneaux(medecinId, jour)) {
                if (creneau.libre()) {
                    return jour;
                }
            }
        }
        return null;
    }
}
