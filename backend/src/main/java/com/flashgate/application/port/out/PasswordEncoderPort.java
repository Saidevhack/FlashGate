package com.flashgate.application.port.out;

/**
 * Outbound port for hashing and verifying user passwords.
 */
public interface PasswordEncoderPort {
    String encode(String rawPassword);
    boolean matches(String rawPassword, String encodedPassword);
}

