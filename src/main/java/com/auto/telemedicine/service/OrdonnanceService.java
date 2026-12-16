package com.auto.telemedicine.service;

import com.auto.telemedicine.entity.Consultation;
import com.auto.telemedicine.entity.Medicament;
import com.auto.telemedicine.entity.RendezVous;
import com.auto.telemedicine.repository.ConsultationRepository;
import com.auto.telemedicine.repository.MedicamentRepository;
import com.auto.telemedicine.security.AccesRefuseException;
import com.auto.telemedicine.security.CurrentUser;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import jakarta.transaction.Transactional;

import java.time.format.DateTimeFormatter;
import java.util.List;

// Digital prescriptions
@ApplicationScoped
@Transactional
public class OrdonnanceService {

    @Inject
    private CurrentUser currentUser;

    @Inject
    private ConsultationRepository consultationRepository;

    @Inject
    private MedicamentRepository medicamentRepository;

    // The consultation a new prescription is written for
    public PreparationOrdonnance preparer(Long rendezVousId) {
        Consultation consultation = maConsultation(rendezVousId);
        RendezVous rdv = consultation.getRendezVous();
        return new PreparationOrdonnance(rdv.getPatient().getId(),
                rdv.getPatient().getPrenom() + " " + rdv.getPatient().getNom(),
                consultation.getDebut().format(DateTimeFormatter.ofPattern("dd/MM/yyyy")),
                consultation.getDiagnostic(),
                consultation.getDossier().getAllergies());
    }

    // The catalogue of medicines
    public List<Medicament> medicaments(String recherche) {
        currentUser.exigerMedecin();
        return medicamentRepository.rechercher(recherche == null ? "" : recherche.trim());
    }

    // A consultation exists only once it has started: the doctor must have held it
    private Consultation maConsultation(Long rendezVousId) {
        currentUser.exigerMedecin();
        Consultation consultation = consultationRepository.findByRendezVous(rendezVousId);
        if (consultation == null) {
            throw new IllegalArgumentException("Aucune consultation pour ce rendez-vous");
        }
        if (!consultation.getRendezVous().getMedecin().getId().equals(currentUser.getId())) {
            throw new AccesRefuseException("Cette consultation n'est pas la vôtre");
        }
        return consultation;
    }
}
