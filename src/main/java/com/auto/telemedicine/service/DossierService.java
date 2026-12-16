package com.auto.telemedicine.service;

import com.auto.telemedicine.entity.Patient;
import com.auto.telemedicine.repository.RendezVousRepository;
import com.auto.telemedicine.security.CurrentUser;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import jakarta.transaction.Transactional;

import java.util.List;

// Medical records
@ApplicationScoped
@Transactional
public class DossierService {

    @Inject
    private CurrentUser currentUser;

    @Inject
    private RendezVousRepository rendezVousRepository;

    // The patients of the logged-in doctor, optionally filtered by name
    public List<Patient> mesPatients(String nom) {
        currentUser.exigerMedecin();
        return rendezVousRepository.findPatientsDuMedecin(currentUser.getId(), nom == null ? "" : nom.trim());
    }
}
