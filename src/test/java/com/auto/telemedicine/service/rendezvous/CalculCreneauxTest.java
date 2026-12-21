package com.auto.telemedicine.service.rendezvous;

import com.auto.telemedicine.entity.Disponibilite;
import com.auto.telemedicine.entity.RendezVous;
import com.auto.telemedicine.entity.enums.StatutRdv;
import org.junit.jupiter.api.Test;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

class CalculCreneauxTest {

    private static final LocalDate LUNDI = LocalDate.of(2026, 12, 14);
    private static final LocalDateTime LA_VEILLE = LUNDI.minusDays(1).atTime(12, 0);

    private static Disponibilite dispo(int jour, String debut, String fin) {
        Disponibilite d = new Disponibilite();
        d.setJourSemaine((short) jour);
        d.setHeureDebut(LocalTime.parse(debut));
        d.setHeureFin(LocalTime.parse(fin));
        return d;
    }

    private static RendezVous rdv(String heure, int duree, StatutRdv statut) {
        RendezVous r = new RendezVous();
        r.setDateHeure(LUNDI.atTime(LocalTime.parse(heure)));
        r.setDureeMin((short) duree);
        r.setStatut(statut);
        return r;
    }

    // "09:00 09:20(pris)"
    private static String texte(List<Creneau> creneaux) {
        return String.join(" ", creneaux.stream()
                .map(c -> c.heure() + (c.libre() ? "" : "(pris)"))
                .toList());
    }

    @Test
    void decoupeEnCreneauxDe20Minutes() {
        var creneaux = CalculCreneaux.calculer(List.of(dispo(1, "09:00", "10:00")), List.of(), LUNDI, LA_VEILLE);
        assertEquals("09:00 09:20 09:40", texte(creneaux));
    }

    @Test
    void ignoreUnResteTropCourt() {
        var creneaux = CalculCreneaux.calculer(List.of(dispo(1, "09:00", "09:50")), List.of(), LUNDI, LA_VEILLE);
        assertEquals("09:00 09:20", texte(creneaux));
    }

    @Test
    void ignoreLesAutresJours() {
        var creneaux = CalculCreneaux.calculer(List.of(dispo(2, "09:00", "10:00")), List.of(), LUNDI, LA_VEILLE);
        assertTrue(creneaux.isEmpty());
    }

    @Test
    void marqueLesCreneauxPris() {
        // 30 minutes from 09:20 also block the 09:40 slot
        var creneaux = CalculCreneaux.calculer(List.of(dispo(1, "09:00", "10:20")),
                List.of(rdv("09:20", 30, StatutRdv.CONFIRME)), LUNDI, LA_VEILLE);
        assertEquals("09:00 09:20(pris) 09:40(pris) 10:00", texte(creneaux));
    }

    @Test
    void unRendezVousAnnuleLibereLeCreneau() {
        var creneaux = CalculCreneaux.calculer(List.of(dispo(1, "09:00", "09:40")),
                List.of(rdv("09:00", 20, StatutRdv.ANNULE)), LUNDI, LA_VEILLE);
        assertEquals("09:00 09:20", texte(creneaux));
    }

    @Test
    void enleveLesCreneauxPasses() {
        var creneaux = CalculCreneaux.calculer(List.of(dispo(1, "09:00", "10:00")), List.of(),
                LUNDI, LUNDI.atTime(9, 20));
        assertEquals("09:40", texte(creneaux));
    }
}
