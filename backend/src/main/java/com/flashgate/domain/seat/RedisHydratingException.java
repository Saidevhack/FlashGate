package com.flashgate.domain.seat;

/**
 * Thrown when Redis seat state is currently being hydrated by another thread.
 */
public class RedisHydratingException extends RuntimeException {
    public RedisHydratingException(Long eventId) {
        super("Seat map is hydrating for event: " + eventId);
    }
}

