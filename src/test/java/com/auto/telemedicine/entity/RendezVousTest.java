package com.auto.telemedicine.entity;

import com.auto.telemedicine.entity.enums.StatutRdv;
import org.junit.jupiter.api.Test;

import java.time.LocalDateTime;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class RendezVousTest {

    private static RendezVous rdv(StatutRdv statut) {
        RendezVous r = new RendezVous();
        r.setStatut(statut);
        return r;
    }

    @Test
    void parcoursNormal() {
        RendezVous r = new RendezVous(); // PLANIFIE
        r.confirmer();
        r.demarrer();
        r.terminer();
        assertEquals(StatutRdv.TERMINE, r.getStatut());
    }

    @Test
    void annulerEtAbsentAvantLaConsultation() {
        RendezVous annule = rdv(StatutRdv.PLANIFIE);
        annule.annuler();
        assertEquals(StatutRdv.ANNULE, annule.getStatut());

        RendezVous absent = rdv(StatutRdv.CONFIRME);
        absent.marquerAbsent();
        assertEquals(StatutRdv.ABSENT, absent.getStatut());
    }

    @Test
    void refuseLesTransitionsInterdites() {
        assertThrows(TransitionInvalideException.class, rdv(StatutRdv.PLANIFIE)::demarrer);
        assertThrows(TransitionInvalideException.class, rdv(StatutRdv.CONFIRME)::terminer);
        assertThrows(TransitionInvalideException.class, rdv(StatutRdv.EN_COURS)::annuler);
        assertThrows(TransitionInvalideException.class, rdv(StatutRdv.TERMINE)::annuler);
        assertThrows(TransitionInvalideException.class, rdv(StatutRdv.ANNULE)::confirmer);
        assertThrows(TransitionInvalideException.class, rdv(StatutRdv.ABSENT)::marquerAbsent);
    }

    @Test
    void reporterDemandeUneNouvelleConfirmation() {
        RendezVous r = rdv(StatutRdv.CONFIRME);
        LocalDateTime nouvelleDate = LocalDateTime.of(2027, 1, 4, 9, 0);
        r.reporter(nouvelleDate);
        assertEquals(StatutRdv.PLANIFIE, r.getStatut());
        assertEquals(nouvelleDate, r.getDateHeure());
        assertThrows(TransitionInvalideException.class, () -> rdv(StatutRdv.TERMINE).reporter(nouvelleDate));
    }

    @Test
    void unRefusNeChangePasLeStatut() {
        RendezVous r = rdv(StatutRdv.TERMINE);
        assertThrows(TransitionInvalideException.class, r::annuler);
        assertEquals(StatutRdv.TERMINE, r.getStatut());
    }
}
