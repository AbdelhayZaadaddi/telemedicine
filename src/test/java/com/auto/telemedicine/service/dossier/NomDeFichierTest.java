package com.auto.telemedicine.service.dossier;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;

// The name of an uploaded file is chosen by the user: it must be cleaned
class NomDeFichierTest {

    @Test
    void retireLesDossiers() {
        assertEquals("bilan.pdf", DocumentService.nomPropre("../../etc/bilan.pdf"));
        assertEquals("bilan.pdf", DocumentService.nomPropre("C:\\docs\\bilan.pdf"));
    }

    @Test
    void retireLesCaracteresDangereuxEtDonneUnNomParDefaut() {
        assertEquals("ab.pdf", DocumentService.nomPropre("a\"\r\nb.pdf"));
        assertEquals("document", DocumentService.nomPropre("   "));
        assertEquals("document", DocumentService.nomPropre(null));
        assertEquals(200, DocumentService.nomPropre("x".repeat(300) + ".pdf").length());
    }
}
