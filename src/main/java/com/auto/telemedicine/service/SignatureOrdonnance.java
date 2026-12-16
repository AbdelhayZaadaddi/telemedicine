package com.auto.telemedicine.service;

import com.auto.telemedicine.entity.LigneOrdonnance;
import com.auto.telemedicine.entity.Ordonnance;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.util.Comparator;
import java.util.HexFormat;

// The fingerprint of a prescription: SHA-256 of everything it says. If one value changes
// afterwards, the fingerprint computed again is different.
public final class SignatureOrdonnance {

    private static final char SEPARATEUR = '\u001F';

    private SignatureOrdonnance() {
    }

    public static String empreinte(Ordonnance o) {
        StringBuilder contenu = new StringBuilder();
        ajouter(contenu, o.getNumero(),
                o.getConsultation().getRendezVous().getMedecin().getId(),
                o.getConsultation().getRendezVous().getPatient().getId(),
                o.getDateEmission(), o.getDateValidite());
        // Always in the same order, whatever order the database returns
        o.getLignes().stream()
                .sorted(Comparator.comparing((LigneOrdonnance l) -> l.getMedicament().getId())
                        .thenComparing(LigneOrdonnance::getPosologie)
                        .thenComparing(LigneOrdonnance::getDureeJours)
                        .thenComparing(LigneOrdonnance::getQuantite))
                .forEach(l -> ajouter(contenu, l.getMedicament().getId(), l.getPosologie(), l.getDureeJours(),
                        l.getQuantite(), l.getInstructions()));
        try {
            byte[] hash = MessageDigest.getInstance("SHA-256")
                    .digest(contenu.toString().getBytes(StandardCharsets.UTF_8));
            return HexFormat.of().formatHex(hash);
        } catch (NoSuchAlgorithmException e) {
            throw new IllegalStateException(e); // SHA-256 exists in every Java
        }
    }

    private static void ajouter(StringBuilder contenu, Object... valeurs) {
        for (Object valeur : valeurs) {
            contenu.append(valeur == null ? "" : valeur).append(SEPARATEUR);
        }
    }
}
