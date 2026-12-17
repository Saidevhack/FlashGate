package com.flashgate.domain.auth;

/**
 * Thrown when login fails due to an unknown email or incorrect password.
 */
public class InvalidCredentialsException extends RuntimeException {
    public InvalidCredentialsException() {
        super("Invalid email or password");
    }
}

