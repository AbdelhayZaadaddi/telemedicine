package com.auto.telemedicine.resource;

import com.auto.telemedicine.repository.rendezvous.RendezVousRepository;
import com.auto.telemedicine.repository.utilisateur.MedecinRepository;
import com.auto.telemedicine.repository.utilisateur.PatientRepository;
import jakarta.enterprise.context.RequestScoped;
import jakarta.inject.Inject;
import jakarta.ws.rs.GET;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.Produces;
import jakarta.ws.rs.core.MediaType;
import java.util.LinkedHashMap;
import java.util.Map;

// Checks that the application runs and can read the database.
// URL: GET /telemedicine/api/health
// Answer: {"status":"ok","patients":2,"medecins":2,"rendezVous":3}
@Path("/health")
@RequestScoped
public class HealthResource {

    @Inject
    private PatientRepository patientRepository;

    @Inject
    private MedecinRepository medecinRepository;

    @Inject
    private RendezVousRepository rendezVousRepository;

    @GET
    @Produces(MediaType.APPLICATION_JSON)
    public Map<String, Object> health() {
        Map<String, Object> result = new LinkedHashMap<>(); // keeps the order of the keys
        result.put("status", "ok");
        result.put("patients", patientRepository.count());
        result.put("medecins", medecinRepository.count());
        result.put("rendezVous", rendezVousRepository.count());
        return result;
    }
}
