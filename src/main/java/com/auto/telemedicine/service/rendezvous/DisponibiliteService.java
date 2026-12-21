package com.auto.telemedicine.service.rendezvous;

import com.auto.telemedicine.entity.Disponibilite;
import com.auto.telemedicine.repository.rendezvous.DisponibiliteRepository;
import com.auto.telemedicine.repository.utilisateur.MedecinRepository;
import com.auto.telemedicine.security.AccesRefuseException;
import com.auto.telemedicine.security.CurrentUser;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import jakarta.transaction.Transactional;
import java.time.LocalTime;
import java.util.List;

// "Mes disponibilités": the logged-in doctor manages their weekly time slots.
// Used by the JSF page (web/DisponibilitesBean) and the REST API (resource/DisponibiliteResource).
//
// Access rule: the doctor always comes from currentUser. When an id is given (edit / delete),
// we check that the slot belongs to the logged-in doctor.
@ApplicationScoped
@Transactional
public class DisponibiliteService {

    @Inject
    private CurrentUser currentUser;

    @Inject
    private DisponibiliteRepository disponibiliteRepository;

    @Inject
    private MedecinRepository medecinRepository;

    public List<Disponibilite> mesDisponibilites() {
        currentUser.exigerMedecin();
        return disponibiliteRepository.findByMedecin(currentUser.getId());
    }

    public Disponibilite ajouter(Short jourSemaine, LocalTime heureDebut, LocalTime heureFin) {
        currentUser.exigerMedecin();
        verifierRegles(jourSemaine, heureDebut, heureFin, null);

        Disponibilite disponibilite = new Disponibilite();
        disponibilite.setMedecin(medecinRepository.findById(currentUser.getId()));
        disponibilite.setJourSemaine(jourSemaine);
        disponibilite.setHeureDebut(heureDebut);
        disponibilite.setHeureFin(heureFin);
        return disponibiliteRepository.create(disponibilite);
    }

    public Disponibilite modifier(Long id, Short jourSemaine, LocalTime heureDebut, LocalTime heureFin) {
        Disponibilite disponibilite = trouverLaMienne(id);
        verifierRegles(jourSemaine, heureDebut, heureFin, id);

        // The object is managed (loaded in this transaction): changes are saved at the end
        disponibilite.setJourSemaine(jourSemaine);
        disponibilite.setHeureDebut(heureDebut);
        disponibilite.setHeureFin(heureFin);
        return disponibilite;
    }

    public void supprimer(Long id) {
        Disponibilite disponibilite = trouverLaMienne(id);
        disponibiliteRepository.delete(disponibilite.getId());
    }

    // Loads a slot and checks that it belongs to the logged-in doctor
    private Disponibilite trouverLaMienne(Long id) {
        currentUser.exigerMedecin();
        Disponibilite disponibilite = disponibiliteRepository.findById(id);
        if (disponibilite == null) {
            throw new IllegalArgumentException("Disponibilité introuvable");
        }
        if (!disponibilite.getMedecin().getId().equals(currentUser.getId())) {
            throw new AccesRefuseException("Cette disponibilité ne vous appartient pas");
        }
        return disponibilite;
    }

    // The business rules of a slot. idIgnore = the slot being edited (null when adding).
    private void verifierRegles(Short jourSemaine, LocalTime heureDebut, LocalTime heureFin, Long idIgnore) {
        if (jourSemaine == null || jourSemaine < 1 || jourSemaine > 7) {
            throw new IllegalArgumentException("Le jour doit être entre 1 (lundi) et 7 (dimanche)");
        }
        if (heureDebut == null || heureFin == null) {
            throw new IllegalArgumentException("L'heure de début et l'heure de fin sont obligatoires");
        }
        if (!heureFin.isAfter(heureDebut)) {
            throw new IllegalArgumentException("L'heure de fin doit être après l'heure de début");
        }
        Long ignore = (idIgnore == null) ? -1L : idIgnore;
        if (disponibiliteRepository.chevauche(currentUser.getId(), jourSemaine, heureDebut, heureFin, ignore)) {
            throw new IllegalArgumentException("Ce créneau chevauche une autre disponibilité du même jour");
        }
    }
}
