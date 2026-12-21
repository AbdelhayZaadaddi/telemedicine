package com.auto.telemedicine.service.ordonnance;

import com.auto.telemedicine.entity.*;
import org.junit.jupiter.api.Test;
import java.time.LocalDate;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotEquals;

class SignatureOrdonnanceTest {

    @Test
    void memeContenuMemeEmpreinte() {
        assertEquals(SignatureOrdonnance.empreinte(ordonnance("3 fois par jour")),
                SignatureOrdonnance.empreinte(ordonnance("3 fois par jour")));
        assertEquals(64, SignatureOrdonnance.empreinte(ordonnance("3 fois par jour")).length());
    }

    @Test
    void unChangementSeVoit() {
        assertNotEquals(SignatureOrdonnance.empreinte(ordonnance("3 fois par jour")),
                SignatureOrdonnance.empreinte(ordonnance("4 fois par jour")));
    }

    private static Ordonnance ordonnance(String posologie) {
        Medecin medecin = new Medecin();
        medecin.setId(1L);
        Patient patient = new Patient();
        patient.setId(3L);
        RendezVous rdv = new RendezVous();
        rdv.setMedecin(medecin);
        rdv.setPatient(patient);
        Consultation consultation = new Consultation();
        consultation.setRendezVous(rdv);
        Medicament medicament = new Medicament();
        medicament.setId(1);

        LigneOrdonnance ligne = new LigneOrdonnance();
        ligne.setMedicament(medicament);
        ligne.setPosologie(posologie);
        ligne.setDureeJours((short) 5);
        ligne.setQuantite((short) 1);

        Ordonnance o = new Ordonnance();
        o.setNumero("ORD-2026-000002");
        o.setConsultation(consultation);
        o.setDateEmission(LocalDate.of(2026, 12, 16));
        o.setDateValidite(LocalDate.of(2027, 1, 15));
        o.addLigne(ligne);
        return o;
    }
}
