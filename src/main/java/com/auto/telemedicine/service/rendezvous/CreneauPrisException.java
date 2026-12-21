package com.auto.telemedicine.service.rendezvous;

// The chosen slot has just been taken by someone else: the patient must choose another one
public class CreneauPrisException extends IllegalArgumentException {

    public CreneauPrisException() {
        super("Ce créneau vient d'être pris. Choisissez un autre horaire.");
    }
}
