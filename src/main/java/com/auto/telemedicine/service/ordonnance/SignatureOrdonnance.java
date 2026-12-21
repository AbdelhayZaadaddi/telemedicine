package com.auto.telemedicine.service.ordonnance;

import com.auto.telemedicine.entity.LigneOrdonnance;
import com.auto.telemedicine.entity.Ordonnance;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.util.ArrayList;
import java.util.HexFormat;
import java.util.List;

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
        List<LigneOrdonnance> lignes = new ArrayList<>(o.getLignes());
        lignes.sort(SignatureOrdonnance::comparer);
        for (LigneOrdonnance l : lignes) {
            ajouter(contenu, l.getMedicament().getId(), l.getPosologie(), l.getDureeJours(),
                    l.getQuantite(), l.getInstructions());
        }
        try {
            byte[] hash = MessageDigest.getInstance("SHA-256")
                    .digest(contenu.toString().getBytes(StandardCharsets.UTF_8));
            return HexFormat.of().formatHex(hash);
        } catch (NoSuchAlgorithmException e) {
            throw new IllegalStateException(e); // SHA-256 exists in every Java
        }
    }

    // Order of two lines: by medicine, then dosage, then duration, then quantity.
    // A negative result means "a comes first".
    private static int comparer(LigneOrdonnance a, LigneOrdonnance b) {
        int resultat = a.getMedicament().getId().compareTo(b.getMedicament().getId());
        if (resultat == 0) {
            resultat = a.getPosologie().compareTo(b.getPosologie());
        }
        if (resultat == 0) {
            resultat = a.getDureeJours().compareTo(b.getDureeJours());
        }
        if (resultat == 0) {
            resultat = a.getQuantite().compareTo(b.getQuantite());
        }
        return resultat;
    }

    private static void ajouter(StringBuilder contenu, Object... valeurs) {
        for (Object valeur : valeurs) {
            contenu.append(valeur == null ? "" : valeur).append(SEPARATEUR);
        }
    }
}
