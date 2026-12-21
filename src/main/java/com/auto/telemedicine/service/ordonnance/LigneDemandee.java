package com.auto.telemedicine.service.ordonnance;

// One line the doctor asks to prescribe
public record LigneDemandee(Integer medicamentId, String posologie, Short dureeJours, Short quantite,
                            String instructions) {
}
