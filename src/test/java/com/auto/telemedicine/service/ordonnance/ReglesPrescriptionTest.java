package com.auto.telemedicine.service.ordonnance;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertThrows;

class ReglesPrescriptionTest {

    @Test
    void accepteUneLigneComplete() {
        assertDoesNotThrow(() -> ReglesPrescription.verifier("Paracétamol", "3 par jour", (short) 5, (short) 1));
    }

    @Test
    void refuseUneLigneIncompleteOuHorsLimites() {
        refuse(" ", (short) 5, (short) 1);
        refuse("x".repeat(201), (short) 5, (short) 1);
        refuse("3 par jour", (short) 0, (short) 1);
        refuse("3 par jour", (short) 366, (short) 1);
        refuse("3 par jour", (short) 5, null);
        refuse("3 par jour", (short) 5, (short) 101);
    }

    private static void refuse(String posologie, Short duree, Short quantite) {
        assertThrows(IllegalArgumentException.class,
                () -> ReglesPrescription.verifier("Paracétamol", posologie, duree, quantite));
    }
}
