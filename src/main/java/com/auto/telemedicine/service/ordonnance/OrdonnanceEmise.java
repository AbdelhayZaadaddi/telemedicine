package com.auto.telemedicine.service.ordonnance;

// What the screen shows after signing
public record OrdonnanceEmise(Long id, String numero, String dateValidite, String signature) {
}
