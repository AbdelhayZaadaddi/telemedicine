package com.auto.telemedicine.repository.utilisateur;

import com.auto.telemedicine.entity.Patient;
import com.auto.telemedicine.repository.GenericRepository;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.transaction.Transactional;

// @Transactional: WildFly opens and commits a transaction around each method
@ApplicationScoped
@Transactional
public class PatientRepository extends GenericRepository<Patient, Long> {

    public PatientRepository() {
        super(Patient.class);
    }
}
