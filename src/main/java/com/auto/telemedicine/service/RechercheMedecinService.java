package com.auto.telemedicine.service;

import com.auto.telemedicine.entity.Medecin;
import com.auto.telemedicine.entity.Specialite;
import com.auto.telemedicine.repository.MedecinRepository;
import com.auto.telemedicine.repository.SpecialiteRepository;
import com.auto.telemedicine.security.CurrentUser;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import jakarta.transaction.Transactional;

import java.time.LocalDate;
import java.util.List;

// Search of a doctor by a patient
@ApplicationScoped
@Transactional
public class RechercheMedecinService {

    @Inject
    private CurrentUser currentUser;

    @Inject
    private MedecinRepository medecinRepository;

    @Inject
    private SpecialiteRepository specialiteRepository;

    public List<Specialite> specialites() {
        return specialiteRepository.findAllTriees();
    }

    // Every filter is optional (null or empty = not used)
    public List<Medecin> rechercher(Integer specialiteId, LocalDate date, String nom) {
        currentUser.exigerPatient();

        Short jour = null;
        if (date != null) {
            if (date.isBefore(LocalDate.now())) {
                throw new IllegalArgumentException("La date ne peut pas être dans le passé");
            }
            jour = (short) date.getDayOfWeek().getValue(); // Monday = 1 ... Sunday = 7
        }

        String nomCherche = (nom == null || nom.isBlank()) ? null : nom.trim();

        return medecinRepository.rechercher(specialiteId, jour, nomCherche);
    }
}
