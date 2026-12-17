package com.flashgate.domain.auth;

import java.time.Instant;

/**
 * Pure domain model representing a registered FlashGate user.
 */
public record User(
        Long id,
        String name,
        String email,
        String passwordHash,
        Instant createdAt,
        Instant updatedAt
) {
}

