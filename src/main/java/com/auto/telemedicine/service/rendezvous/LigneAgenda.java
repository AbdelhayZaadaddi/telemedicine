package com.auto.telemedicine.service.rendezvous;

import com.auto.telemedicine.entity.RendezVous;
import java.time.LocalTime;

// One row of the doctor's agenda: an appointment, or a free slot (rendezVous = null)
public record LigneAgenda(LocalTime heure, RendezVous rendezVous) {
}
