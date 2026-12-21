package com.auto.telemedicine.service.salleattente;

import com.auto.telemedicine.entity.enums.StatutAttente;
import java.time.LocalDateTime;

// What the patient sees. position is 0 when not waiting any more (called, left...).
public record EtatAttente(StatutAttente statut, int position, int attenteMinutes, LocalDateTime heureArrivee) {
}
