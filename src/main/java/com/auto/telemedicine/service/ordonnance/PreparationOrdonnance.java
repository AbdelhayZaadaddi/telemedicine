package com.auto.telemedicine.service.ordonnance;

// What the "Nouvelle ordonnance" screen shows about the consultation
public record PreparationOrdonnance(Long patientId, String patient, String date, String diagnostic,
                                    String allergies) {
}
