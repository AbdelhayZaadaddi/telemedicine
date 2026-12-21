package com.auto.telemedicine.service.rendezvous;

import com.auto.telemedicine.entity.Disponibilite;
import com.auto.telemedicine.entity.RendezVous;
import com.auto.telemedicine.entity.enums.StatutRdv;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

// The calculation of the slots of one day. No database here, so it is easy to test.
//   slots = availability of that weekday, cut every 20 minutes
//   - past slots are removed
//   - slots used by an appointment (not cancelled) are marked "not free"
public final class CalculCreneaux {

    public static final int DUREE_MIN = 20;

    private CalculCreneaux() {
    }

    // disponibilites: all the weekly slots of the doctor, sorted by start time
    // rendezVous:     the appointments of the doctor on that date
    // maintenant:     the current date and time
    public static List<Creneau> calculer(List<Disponibilite> disponibilites, List<RendezVous> rendezVous,
                                         LocalDate date, LocalDateTime maintenant) {
        int jour = date.getDayOfWeek().getValue(); // Monday = 1 ... Sunday = 7
        List<Creneau> creneaux = new ArrayList<>();

        for (Disponibilite d : disponibilites) {
            if (d.getJourSemaine() != jour) {
                continue;
            }
            LocalDateTime debut = date.atTime(d.getHeureDebut());
            LocalDateTime finPlage = date.atTime(d.getHeureFin());

            // A slot is kept only if it ends before the end of the availability
            while (!debut.plusMinutes(DUREE_MIN).isAfter(finPlage)) {
                if (debut.isAfter(maintenant)) {
                    creneaux.add(new Creneau(debut.toLocalTime(), estLibre(debut, rendezVous)));
                }
                debut = debut.plusMinutes(DUREE_MIN);
            }
        }
        return creneaux;
    }

    // Free = no appointment overlaps it (an appointment can last more than 20 minutes)
    private static boolean estLibre(LocalDateTime debut, List<RendezVous> rendezVous) {
        LocalDateTime fin = debut.plusMinutes(DUREE_MIN);
        for (RendezVous rdv : rendezVous) {
            LocalDateTime debutRdv = rdv.getDateHeure();
            LocalDateTime finRdv = debutRdv.plusMinutes(rdv.getDureeMin());
            if (rdv.getStatut() != StatutRdv.ANNULE && debutRdv.isBefore(fin) && finRdv.isAfter(debut)) {
                return false;
            }
        }
        return true;
    }
}
