package com.auto.telemedicine.service.salleattente;

import com.auto.telemedicine.entity.RendezVous;
import com.auto.telemedicine.entity.SalleAttente;
import com.auto.telemedicine.entity.enums.StatutAttente;
import com.auto.telemedicine.entity.enums.StatutRdv;
import com.auto.telemedicine.repository.rendezvous.RendezVousRepository;
import com.auto.telemedicine.repository.rendezvous.SalleAttenteRepository;
import com.auto.telemedicine.security.AccesRefuseException;
import com.auto.telemedicine.security.CurrentUser;
import com.auto.telemedicine.service.rendezvous.CalculCreneaux;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.enterprise.event.Event;
import jakarta.inject.Inject;
import jakarta.transaction.Transactional;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

// The virtual waiting room, patient side
@ApplicationScoped
@Transactional
public class SalleAttenteService {

    // The room opens this long before the appointment
    public static final int OUVERTURE_MINUTES = 15;

    @Inject
    private CurrentUser currentUser;

    @Inject
    private RendezVousRepository rendezVousRepository;

    @Inject
    private SalleAttenteRepository salleAttenteRepository;

    @Inject
    private Event<SalleAttenteChangee> salleChangee;

    // true from 15 minutes before the appointment until its end
    public static boolean estOuverte(LocalDateTime debutRdv, int dureeMin, LocalDateTime maintenant) {
        return !maintenant.isBefore(debutRdv.minusMinutes(OUVERTURE_MINUTES))
                && maintenant.isBefore(debutRdv.plusMinutes(dureeMin));
    }

    public EtatAttente rejoindre(Long rendezVousId) {
        RendezVous rdv = monRendezVous(rendezVousId);
        if (rdv.getStatut() != StatutRdv.CONFIRME) {
            throw new IllegalArgumentException("Le rendez-vous doit d'abord être confirmé par le médecin");
        }
        if (!estOuverte(rdv.getDateHeure(), rdv.getDureeMin(), LocalDateTime.now())) {
            throw new IllegalArgumentException("La salle d'attente ouvre " + OUVERTURE_MINUTES
                    + " minutes avant le rendez-vous");
        }
        SalleAttente entree = salleAttenteRepository.findByRendezVous(rendezVousId);
        if (entree == null) {
            entree = new SalleAttente(); // EN_ATTENTE, arrived now
            entree.setRendezVous(rdv);
            salleAttenteRepository.create(entree);
        } else if (entree.getStatut() == StatutAttente.ABANDON) {
            entree.revenir();
        }
        salleChangee.fire(new SalleAttenteChangee());
        return etatDe(rdv, entree);
    }

    // null if the patient never joined
    public EtatAttente etat(Long rendezVousId) {
        RendezVous rdv = monRendezVous(rendezVousId);
        SalleAttente entree = salleAttenteRepository.findByRendezVous(rendezVousId);
        return entree == null ? null : etatDe(rdv, entree);
    }

    public void quitter(Long rendezVousId) {
        monRendezVous(rendezVousId);
        SalleAttente entree = salleAttenteRepository.findByRendezVous(rendezVousId);
        if (entree == null) {
            throw new IllegalArgumentException("Vous n'êtes pas dans la salle d'attente");
        }
        entree.abandonner();
        salleChangee.fire(new SalleAttenteChangee());
    }

    // The patient closed the page. Called by the server itself (websocket/Connexions), never
    // with a value sent by a browser: the email is the one of the closed connection.
    public void quitterApresDeconnexion(String emailPatient) {
        List<SalleAttente> entrees = salleAttenteRepository.findEnAttente(emailPatient, LocalDate.now());
        entrees.forEach(SalleAttente::abandonner);
        if (!entrees.isEmpty()) {
            salleChangee.fire(new SalleAttenteChangee());
        }
    }

    private EtatAttente etatDe(RendezVous rdv, SalleAttente entree) {
        int position = 0;
        if (entree.getStatut() == StatutAttente.EN_ATTENTE) {
            List<SalleAttente> file = salleAttenteRepository.findFile(
                    rdv.getMedecin().getId(), rdv.getDateHeure().toLocalDate());
            position = file.indexOf(entree) + 1;
        }
        int attente = Math.max(0, position - 1) * CalculCreneaux.DUREE_MIN;
        return new EtatAttente(entree.getStatut(), position, attente, entree.getHeureArrivee());
    }

    private RendezVous monRendezVous(Long rendezVousId) {
        currentUser.exigerPatient();
        RendezVous rdv = rendezVousRepository.findById(rendezVousId);
        if (rdv == null) {
            throw new IllegalArgumentException("Rendez-vous introuvable");
        }
        if (!rdv.getPatient().getId().equals(currentUser.getId())) {
            throw new AccesRefuseException("Ce rendez-vous ne vous appartient pas");
        }
        return rdv;
    }
}
