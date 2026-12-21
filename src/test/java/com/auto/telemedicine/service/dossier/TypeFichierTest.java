package com.auto.telemedicine.service.dossier;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;

class TypeFichierTest {

    @Test
    void reconnaitLesFormatsAcceptesParLeurContenu() {
        assertEquals(TypeFichier.PDF, TypeFichier.reconnaitre("%PDF-1.7".getBytes()));
        assertEquals(TypeFichier.PNG, TypeFichier.reconnaitre(new byte[]{(byte) 0x89, 'P', 'N', 'G', 13}));
        assertEquals(TypeFichier.JPEG, TypeFichier.reconnaitre(new byte[]{(byte) 0xFF, (byte) 0xD8, (byte) 0xFF, 0}));
    }

    @Test
    void refuseLeReste() {
        assertNull(TypeFichier.reconnaitre("<html></html>".getBytes()));
        assertNull(TypeFichier.reconnaitre(new byte[]{'%'}));
        assertNull(TypeFichier.reconnaitre(new byte[0]));
    }
}
