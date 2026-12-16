package com.auto.telemedicine.entity;

// The requested change of status is not allowed (e.g. cancelling a finished appointment).
// It is an IllegalArgumentException, so the pages show the message and the API answers 400.
public class TransitionInvalideException extends IllegalArgumentException {

    public TransitionInvalideException(String message) {
        super(message);
    }
}
