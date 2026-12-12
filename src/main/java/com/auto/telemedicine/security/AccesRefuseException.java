package com.auto.telemedicine.security;

// Thrown by a service when the logged-in user is not allowed to do something
// (wrong role, or data that belongs to someone else).
// RuntimeException: in a @Transactional method it also cancels (rolls back) the transaction.
public class AccesRefuseException extends RuntimeException {

    public AccesRefuseException(String message) {
        super(message);
    }
}
