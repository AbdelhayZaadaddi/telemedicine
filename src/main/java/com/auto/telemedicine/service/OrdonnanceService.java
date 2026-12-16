package com.auto.telemedicine.service;

import com.auto.telemedicine.entity.Consultation;
import com.auto.telemedicine.entity.LigneOrdonnance;
import com.auto.telemedicine.entity.Ordonnance;
import com.auto.telemedicine.entity.Medicament;
import com.auto.telemedicine.entity.RendezVous;
import com.auto.telemedicine.repository.ConsultationRepository;
import com.auto.telemedicine.repository.MedicamentRepository;
import com.auto.telemedicine.repository.OrdonnanceRepository;
import com.auto.telemedicine.security.AccesRefuseException;
import com.auto.telemedicine.security.CurrentUser;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import jakarta.transaction.Transactional;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.List;

// Digital prescriptions
@ApplicationScoped
@Transactional
public class OrdonnanceService {

    public static final int VALIDITE_JOURS = 30;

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

    @Inject
    private OrdonnanceRepository ordonnanceRepository;

    // Signs and issues the prescription. Once issued it is never modified, only cancelled.
    public OrdonnanceEmise emettre(Long rendezVousId, List<LigneDemandee> demandees) {
        Consultation consultation = maConsultation(rendezVousId);
        if (demandees.isEmpty()) {
            throw new IllegalArgumentException("Ajoutez au moins un médicament");
        }

        Ordonnance ordonnance = new Ordonnance();
        ordonnance.setConsultation(consultation);
        ordonnance.setDateEmission(LocalDate.now());
        ordonnance.setDateValidite(LocalDate.now().plusDays(VALIDITE_JOURS));
        demandees.forEach(d -> ordonnance.addLigne(ligne(d)));
        // The number is taken only once every line is valid
        ordonnance.setNumero(String.format("ORD-%d-%06d",
                LocalDate.now().getYear(), ordonnanceRepository.prochainNumero()));
        ordonnance.setSignatureHash(SignatureOrdonnance.empreinte(ordonnance));
        ordonnanceRepository.create(ordonnance);

        return new OrdonnanceEmise(ordonnance.getNumero(),
                ordonnance.getDateValidite().format(DateTimeFormatter.ofPattern("dd/MM/yyyy")),
                ordonnance.getSignatureHash());
    }

    private LigneOrdonnance ligne(LigneDemandee demandee) {
        Medicament medicament = demandee.medicamentId() == null ? null
                : medicamentRepository.findById(demandee.medicamentId());
        if (medicament == null) {
            throw new IllegalArgumentException("Médicament inconnu");
        }
        String nom = medicament.getDenomination();
        if (demandee.posologie() == null || demandee.posologie().isBlank()) {
            throw new IllegalArgumentException(nom + " : indiquez la posologie");
        }
        if (demandee.dureeJours() == null || demandee.dureeJours() < 1 || demandee.dureeJours() > 365) {
            throw new IllegalArgumentException(nom + " : la durée doit être entre 1 et 365 jours");
        }
        if (demandee.quantite() == null || demandee.quantite() < 1 || demandee.quantite() > 100) {
            throw new IllegalArgumentException(nom + " : la quantité doit être entre 1 et 100");
        }
        LigneOrdonnance ligne = new LigneOrdonnance();
        ligne.setMedicament(medicament);
        ligne.setPosologie(demandee.posologie().trim());
        ligne.setDureeJours(demandee.dureeJours());
        ligne.setQuantite(demandee.quantite());
        String instructions = demandee.instructions();
        ligne.setInstructions(instructions == null || instructions.isBlank() ? null : instructions.trim());
        return ligne;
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
