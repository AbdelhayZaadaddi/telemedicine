package com.auto.telemedicine.service.rendezvous;

import java.time.LocalTime;

// One bookable time of a day. libre = false: already taken by an appointment.
public record Creneau(LocalTime heure, boolean libre) {
}
