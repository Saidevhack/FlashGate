package com.flashgate.domain.auth;

/**
 * Thrown when attempting to register with an email that already exists.
 */
public class DuplicateEmailException extends RuntimeException {
    public DuplicateEmailException(String email) {
        super("Email already registered: " + email);
    }
}

