package com.auto.telemedicine.service;

import com.auto.telemedicine.entity.Consultation;
import com.auto.telemedicine.entity.LigneOrdonnance;
import com.auto.telemedicine.entity.Medecin;
import com.auto.telemedicine.entity.Ordonnance;
import com.auto.telemedicine.entity.Medicament;
import com.auto.telemedicine.entity.RendezVous;
import com.auto.telemedicine.entity.enums.StatutOrdonnance;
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

        return new OrdonnanceEmise(ordonnance.getId(), ordonnance.getNumero(),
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

    // For the doctor who wrote it, or the patient it was written for
    public DetailOrdonnance detail(Long ordonnanceId) {
        Ordonnance o = accessible(ordonnanceId);
        RendezVous rdv = o.getConsultation().getRendezVous();
        Medecin medecin = rdv.getMedecin();
        DateTimeFormatter jour = DateTimeFormatter.ofPattern("dd/MM/yyyy");
        boolean annulee = o.getStatut() == StatutOrdonnance.ANNULEE;
        return new DetailOrdonnance(o.getId(), o.getNumero(),
                rdv.getPatient().getPrenom() + " " + rdv.getPatient().getNom(),
                "Dr " + medecin.getPrenom() + " " + medecin.getNom(),
                medecin.getSpecialite().getLibelle(), medecin.getNumeroOrdre(),
                o.getDateEmission().format(jour), o.getDateValidite().format(jour),
                annulee, o.getDateValidite().isBefore(LocalDate.now()),
                SignatureOrdonnance.empreinte(o).equals(o.getSignatureHash()),
                currentUser.isMedecin() && !annulee,
                o.getSignatureHash(),
                o.getLignes().stream()
                        .map(l -> new DetailOrdonnance.Ligne(
                                libelle(l.getMedicament()), l.getPosologie(), l.getDureeJours(),
                                l.getQuantite(), l.getInstructions()))
                        .toList());
    }

    // Patient: their own prescriptions
    public List<DetailOrdonnance> mesOrdonnances() {
        currentUser.exigerPatient();
        return ordonnanceRepository.findByPatient(currentUser.getId()).stream()
                .map(o -> detail(o.getId()))
                .toList();
    }

    // Doctor: the prescriptions they wrote
    public List<DetailOrdonnance> ordonnancesEmises() {
        currentUser.exigerMedecin();
        return ordonnanceRepository.findByMedecin(currentUser.getId()).stream()
                .map(o -> detail(o.getId()))
                .toList();
    }

    // Only the doctor who wrote it
    public void annuler(Long ordonnanceId) {
        currentUser.exigerMedecin();
        accessible(ordonnanceId).annuler();
    }

    // "Paracétamol 1 g (Comprimé)"
    public static String libelle(Medicament m) {
        return m.getDenomination()
                + (m.getDosage() == null ? "" : " " + m.getDosage())
                + (m.getForme() == null ? "" : " (" + m.getForme() + ")");
    }

    private Ordonnance accessible(Long ordonnanceId) {
        Ordonnance o = ordonnanceId == null ? null : ordonnanceRepository.findById(ordonnanceId);
        if (o != null) {
            RendezVous rdv = o.getConsultation().getRendezVous();
            if (currentUser.isMedecin() && rdv.getMedecin().getId().equals(currentUser.getId())
                    || currentUser.isPatient() && rdv.getPatient().getId().equals(currentUser.getId())) {
                return o;
            }
        }
        // Same answer for "does not exist" and "not yours"
        throw new AccesRefuseException("Ordonnance inaccessible");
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
