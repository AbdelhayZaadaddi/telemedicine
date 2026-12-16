package com.auto.telemedicine.entity;

import com.auto.telemedicine.entity.enums.StatutAttente;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;

class SalleAttenteTest {

    @Test
    void parcoursNormal() {
        SalleAttente s = new SalleAttente();
        s.appeler();
        assertNotNull(s.getHeureAppel());
        s.entrerEnConsultation();
        s.terminer();
        assertEquals(StatutAttente.TERMINE, s.getStatut());
    }

    @Test
    void quitterPuisRevenir() {
        SalleAttente s = new SalleAttente();
        s.appeler();
        s.abandonner();
        s.revenir();
        assertEquals(StatutAttente.EN_ATTENTE, s.getStatut());
        assertNull(s.getHeureAppel());
    }

    @Test
    void refuseLesTransitionsInterdites() {
        SalleAttente s = new SalleAttente();
        assertThrows(TransitionInvalideException.class, s::entrerEnConsultation);
        assertThrows(TransitionInvalideException.class, s::terminer);
        assertThrows(TransitionInvalideException.class, s::revenir);
    }
}
