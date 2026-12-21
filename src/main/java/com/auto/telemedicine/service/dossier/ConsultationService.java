package com.auto.telemedicine.service.dossier;

import com.auto.telemedicine.entity.Consultation;
import com.auto.telemedicine.entity.DossierMedical;
import com.auto.telemedicine.entity.RendezVous;
import com.auto.telemedicine.entity.SalleAttente;
import com.auto.telemedicine.entity.enums.StatutAttente;
import com.auto.telemedicine.repository.dossier.ConsultationRepository;
import com.auto.telemedicine.repository.dossier.DossierMedicalRepository;
import com.auto.telemedicine.repository.rendezvous.RendezVousRepository;
import com.auto.telemedicine.repository.rendezvous.SalleAttenteRepository;
import com.auto.telemedicine.security.AccesRefuseException;
import com.auto.telemedicine.security.CurrentUser;
import com.auto.telemedicine.service.salleattente.SalleAttenteChangee;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.enterprise.event.Event;
import jakarta.inject.Inject;
import jakarta.transaction.Transactional;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

// The consultation itself, in three steps:
//   1. the doctor calls the patient   (waiting room: APPELE)
//   2. the patient enters             (EN_CONSULTATION, appointment EN_COURS, consultation created)
//   3. the doctor ends it             (TERMINE, end time saved)
@ApplicationScoped
@Transactional
public class ConsultationService {

    @Inject
    private CurrentUser currentUser;

    @Inject
    private RendezVousRepository rendezVousRepository;

    @Inject
    private SalleAttenteRepository salleAttenteRepository;

    @Inject
    private ConsultationRepository consultationRepository;

    @Inject
    private DossierMedicalRepository dossierMedicalRepository;

    @Inject
    private Event<SalleAttenteChangee> salleChangee;

    // Doctor: one patient at a time
    public void appeler(Long rendezVousId) {
        RendezVous rdv = monRendezVousDeMedecin(rendezVousId);
        if (salleAttenteRepository.estOccupe(currentUser.getId(), rdv.getDateHeure().toLocalDate())) {
            throw new IllegalArgumentException("Terminez d'abord la consultation du patient déjà appelé");
        }
        entreeDe(rendezVousId).appeler();
        salleChangee.fire(new SalleAttenteChangee());
    }

    // Patient: answers the call
    public void entrer(Long rendezVousId) {
        RendezVous rdv = monRendezVousDePatient(rendezVousId);
        entreeDe(rendezVousId).entrerEnConsultation();
        rdv.demarrer();

        Consultation consultation = new Consultation();
        consultation.setRendezVous(rdv);
        consultation.setDossier(dossierDe(rdv));
        consultation.setDebut(LocalDateTime.now());
        consultationRepository.create(consultation);
        salleChangee.fire(new SalleAttenteChangee());
    }

    // Doctor: ends the consultation
    public void terminer(Long rendezVousId) {
        RendezVous rdv = monRendezVousDeMedecin(rendezVousId);
        rdv.terminer();
        entreeDe(rendezVousId).terminer();
        consultationRepository.findByRendezVous(rendezVousId).setFin(LocalDateTime.now());
        salleChangee.fire(new SalleAttenteChangee());
    }

    // Doctor: the report of one of their consultations, during or after it
    public CompteRendu compteRendu(Long rendezVousId) {
        RendezVous rdv = monRendezVousDeMedecin(rendezVousId);
        Consultation consultation = consultationDe(rendezVousId);
        return new CompteRendu(rdv.getPatient().getId(),
                rdv.getPatient().getPrenom() + " " + rdv.getPatient().getNom(),
                consultation.getDebut().format(DateTimeFormatter.ofPattern("dd/MM/yyyy à HH:mm")),
                rdv.getMotif(), consultation.getDiagnostic(), consultation.getCompteRendu());
    }

    public void enregistrerCompteRendu(Long rendezVousId, String diagnostic, String compteRendu) {
        monRendezVousDeMedecin(rendezVousId);
        if (diagnostic == null || diagnostic.isBlank()) {
            throw new IllegalArgumentException("Le diagnostic est obligatoire");
        }
        Consultation consultation = consultationDe(rendezVousId);
        consultation.setDiagnostic(diagnostic.trim());
        consultation.setCompteRendu(compteRendu == null || compteRendu.isBlank() ? null : compteRendu.trim());
    }

    private Consultation consultationDe(Long rendezVousId) {
        Consultation consultation = consultationRepository.findByRendezVous(rendezVousId);
        if (consultation == null) {
            throw new IllegalArgumentException("La consultation n'a pas encore commencé");
        }
        return consultation;
    }

    // Doctor: where the patient is, or null if they never joined the waiting room
    public StatutAttente statutAttente(Long rendezVousId) {
        monRendezVousDeMedecin(rendezVousId);
        SalleAttente entree = salleAttenteRepository.findByRendezVous(rendezVousId);
        return entree == null ? null : entree.getStatut();
    }

    private SalleAttente entreeDe(Long rendezVousId) {
        SalleAttente entree = salleAttenteRepository.findByRendezVous(rendezVousId);
        if (entree == null) {
            throw new IllegalArgumentException("Le patient n'est pas dans la salle d'attente");
        }
        return entree;
    }

    // Created at registration; created here if an old account has none
    private DossierMedical dossierDe(RendezVous rdv) {
        DossierMedical dossier = dossierMedicalRepository.findByPatient(rdv.getPatient().getId());
        if (dossier == null) {
            dossier = new DossierMedical();
            dossier.setPatient(rdv.getPatient());
            dossierMedicalRepository.create(dossier);
        }
        return dossier;
    }

    private RendezVous monRendezVousDeMedecin(Long rendezVousId) {
        currentUser.exigerMedecin();
        RendezVous rdv = trouver(rendezVousId);
        if (!rdv.getMedecin().getId().equals(currentUser.getId())) {
            throw new AccesRefuseException("Ce rendez-vous n'est pas le vôtre");
        }
        return rdv;
    }

    private RendezVous monRendezVousDePatient(Long rendezVousId) {
        currentUser.exigerPatient();
        RendezVous rdv = trouver(rendezVousId);
        if (!rdv.getPatient().getId().equals(currentUser.getId())) {
            throw new AccesRefuseException("Ce rendez-vous ne vous appartient pas");
        }
        return rdv;
    }

    private RendezVous trouver(Long rendezVousId) {
        RendezVous rdv = rendezVousRepository.findById(rendezVousId);
        if (rdv == null) {
            throw new IllegalArgumentException("Rendez-vous introuvable");
        }
        return rdv;
    }
}
