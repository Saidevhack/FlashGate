package com.flashgate.domain.queue;

/**
 * Pure domain model representing a user's current state in an event's virtual waiting room.
 */
public record QueueStatus(
        State state,
        Long position,
        Long expiresAtEpochMs
) {
    public enum State {
        WAITING,
        ADMITTED
    }
}

