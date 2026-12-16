package com.auto.telemedicine.entity;

import com.auto.telemedicine.entity.enums.StatutOrdonnance;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class OrdonnanceTest {

    @Test
    void uneOrdonnanceSAnnuleUneSeuleFois() {
        Ordonnance ordonnance = new Ordonnance();
        ordonnance.annuler();
        assertEquals(StatutOrdonnance.ANNULEE, ordonnance.getStatut());
        assertThrows(TransitionInvalideException.class, ordonnance::annuler);
    }
}
