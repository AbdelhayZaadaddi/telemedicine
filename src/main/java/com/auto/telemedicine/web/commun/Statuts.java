package com.auto.telemedicine.web.commun;

import com.auto.telemedicine.entity.enums.StatutRdv;

// How an appointment status is shown in the pages
public final class Statuts {

    private Statuts() {
    }

    // EN_COURS -> "En cours"
    public static String libelle(StatutRdv statut) {
        return switch (statut) {
            case PLANIFIE -> "Planifié";
            case CONFIRME -> "Confirmé";
            case EN_COURS -> "En cours";
            case TERMINE -> "Terminé";
            case ANNULE -> "Annulé";
            case ABSENT -> "Absent";
        };
    }

    // EN_COURS -> "badge-en-cours" (see app.css)
    public static String classeBadge(StatutRdv statut) {
        return "badge-" + statut.name().toLowerCase().replace('_', '-');
    }
}
