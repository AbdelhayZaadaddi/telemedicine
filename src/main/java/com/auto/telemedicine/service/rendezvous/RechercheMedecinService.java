package com.auto.telemedicine.service.rendezvous;

import com.auto.telemedicine.entity.Medecin;
import com.auto.telemedicine.entity.Specialite;
import com.auto.telemedicine.repository.utilisateur.MedecinRepository;
import com.auto.telemedicine.repository.utilisateur.SpecialiteRepository;
import com.auto.telemedicine.security.CurrentUser;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import jakarta.transaction.Transactional;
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
    public List<Medecin> rechercher(Integer specialiteId, String nom) {
        currentUser.exigerPatient();
        String nomCherche = (nom == null || nom.isBlank()) ? null : nom.trim();
        return medecinRepository.rechercher(specialiteId, nomCherche);
    }

    // One active doctor with the specialty loaded, or null
    public Medecin trouver(Long medecinId) {
        currentUser.exigerPatient();
        Medecin medecin = medecinRepository.findById(medecinId);
        if (medecin == null || !medecin.isActif()) {
            return null;
        }
        medecin.getSpecialite().getLibelle(); // read it now: the page is drawn after the transaction
        return medecin;
    }
}
