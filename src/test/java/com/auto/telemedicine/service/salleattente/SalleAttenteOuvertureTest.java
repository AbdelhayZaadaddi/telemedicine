package com.auto.telemedicine.service.salleattente;

import org.junit.jupiter.api.Test;
import java.time.LocalDateTime;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class SalleAttenteOuvertureTest {

    private static final LocalDateTime RDV = LocalDateTime.of(2027, 1, 4, 9, 0);

    @Test
    void ouvre15MinutesAvantEtFermeALaFin() {
        assertFalse(SalleAttenteService.estOuverte(RDV, 20, RDV.minusMinutes(16)));
        assertTrue(SalleAttenteService.estOuverte(RDV, 20, RDV.minusMinutes(15)));
        assertTrue(SalleAttenteService.estOuverte(RDV, 20, RDV.plusMinutes(19)));
        assertFalse(SalleAttenteService.estOuverte(RDV, 20, RDV.plusMinutes(20)));
    }
}
