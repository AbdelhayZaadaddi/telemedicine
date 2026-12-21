package com.auto.telemedicine.service.rendezvous;

import com.auto.telemedicine.entity.Medecin;
import com.auto.telemedicine.entity.RendezVous;
import com.auto.telemedicine.repository.rendezvous.RendezVousRepository;
import com.auto.telemedicine.repository.utilisateur.MedecinRepository;
import com.auto.telemedicine.repository.utilisateur.PatientRepository;
import com.auto.telemedicine.security.AccesRefuseException;
import com.auto.telemedicine.security.CurrentUser;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import jakarta.persistence.PersistenceException;
import jakarta.transaction.Transactional;
import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

// Appointments of the patients
@ApplicationScoped
@Transactional
public class RendezVousService {

    private static final String LIEN_VISIO = "https://visio.telemed.ma/r/";

    @Inject
    private CurrentUser currentUser;

    @Inject
    private CreneauService creneauService;

    @Inject
    private MedecinRepository medecinRepository;

    @Inject
    private PatientRepository patientRepository;

    @Inject
    private RendezVousRepository rendezVousRepository;

    // Books a slot for the logged-in patient
    public RendezVous reserver(Long medecinId, LocalDateTime dateHeure, String motif) {
        currentUser.exigerPatient();

        if (medecinId == null || dateHeure == null) {
            throw new IllegalArgumentException("Le médecin et le créneau sont obligatoires");
        }
        if (motif == null || motif.isBlank()) {
            throw new IllegalArgumentException("Le motif est obligatoire");
        }
        if (motif.length() > 255) {
            throw new IllegalArgumentException("Le motif ne doit pas dépasser 255 caractères");
        }
        Medecin medecin = medecinRepository.findById(medecinId);
        if (medecin == null || !medecin.isActif()) {
            throw new IllegalArgumentException("Médecin introuvable");
        }

        verifierCreneau(medecinId, dateHeure);
        verifierPatientLibre(dateHeure, null);

        RendezVous rdv = new RendezVous(); // status PLANIFIE and 20 minutes by default
        rdv.setPatient(patientRepository.findById(currentUser.getId()));
        rdv.setMedecin(medecin);
        rdv.setDateHeure(dateHeure);
        rdv.setMotif(motif.trim());
        rdv.setLienVisio(LIEN_VISIO + UUID.randomUUID());
        try {
            return rendezVousRepository.create(rdv);
        } catch (PersistenceException e) {
            // Two patients clicked at the same time: the database accepts only the first one
            throw new CreneauPrisException();
        }
    }

    // All the appointments of the logged-in patient, oldest first
    public List<RendezVous> mesRendezVous() {
        currentUser.exigerPatient();
        List<RendezVous> liste = rendezVousRepository.findByPatient(currentUser.getId());
        // read the specialty now: the page is drawn after the transaction
        for (RendezVous r : liste) {
            r.getMedecin().getSpecialite().getLibelle();
        }
        return liste;
    }

    // One upcoming appointment of the logged-in patient, to show it before moving it
    public RendezVous monRendezVousAVenir(Long rendezVousId) {
        RendezVous rdv = trouverLeMienAVenir(rendezVousId);
        rdv.getMedecin().getNom(); // read it now: the page is drawn after the transaction
        return rdv;
    }

    // Moves an appointment to another free slot of the same doctor
    public void reporter(Long rendezVousId, LocalDateTime nouvelleDateHeure) {
        RendezVous rdv = trouverLeMienAVenir(rendezVousId);
        if (nouvelleDateHeure == null) {
            throw new IllegalArgumentException("Le créneau est obligatoire");
        }
        verifierCreneau(rdv.getMedecin().getId(), nouvelleDateHeure);
        verifierPatientLibre(nouvelleDateHeure, rdv.getId());
        rdv.reporter(nouvelleDateHeure);
        try {
            rendezVousRepository.flush(); // write now, to catch a slot taken at the same instant
        } catch (PersistenceException e) {
            throw new CreneauPrisException();
        }
    }

    // Cancels an appointment of the logged-in patient: its slot becomes free again
    public void annuler(Long rendezVousId) {
        trouverLeMienAVenir(rendezVousId).annuler();
    }

    // The appointment must exist, belong to the logged-in patient and not be in the past
    private RendezVous trouverLeMienAVenir(Long rendezVousId) {
        currentUser.exigerPatient();
        RendezVous rdv = rendezVousRepository.findById(rendezVousId);
        if (rdv == null) {
            throw new IllegalArgumentException("Rendez-vous introuvable");
        }
        if (!rdv.getPatient().getId().equals(currentUser.getId())) {
            throw new AccesRefuseException("Ce rendez-vous ne vous appartient pas");
        }
        if (!rdv.getDateHeure().isAfter(LocalDateTime.now())) {
            throw new IllegalArgumentException("Ce rendez-vous est déjà passé");
        }
        return rdv;
    }

    // Never trust the browser: the slot must really exist, be in the future and be free
    private void verifierCreneau(Long medecinId, LocalDateTime dateHeure) {
        for (Creneau creneau : creneauService.creneaux(medecinId, dateHeure.toLocalDate())) {
            if (creneau.heure().equals(dateHeure.toLocalTime())) {
                if (!creneau.libre()) {
                    throw new CreneauPrisException();
                }
                return; // the slot exists and is free
            }
        }
        throw new IllegalArgumentException("Ce créneau n'existe pas ou est passé");
    }

    // A patient cannot be with two doctors at the same time.
    // idIgnore: the appointment being moved (null when booking)
    private void verifierPatientLibre(LocalDateTime debut, Long idIgnore) {
        LocalDateTime fin = debut.plusMinutes(CalculCreneaux.DUREE_MIN);
        for (RendezVous r : rendezVousRepository.findByPatientEtJour(currentUser.getId(), debut.toLocalDate())) {
            // Two appointments overlap if each one starts before the other ends
            boolean chevauche = r.getDateHeure().isBefore(fin)
                    && r.getDateHeure().plusMinutes(r.getDureeMin()).isAfter(debut);
            if (chevauche && !r.getId().equals(idIgnore)) {
                throw new IllegalArgumentException("Vous avez déjà un rendez-vous à cette heure");
            }
        }
    }
}
