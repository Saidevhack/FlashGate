package com.flashgate.domain.queue;

/**
 * Pure domain model representing a user's current state in an event's virtual waiting room.
 */
public record QueueStatus(
        State state,
        Long position,
        Long expiresAtEpochMs,
        String holdId
) {
    public QueueStatus(State state, Long position, Long expiresAtEpochMs) {
        this(state, position, expiresAtEpochMs, null);
    }

    public enum State {
        WAITING,
        ADMITTED,
        PENDING_CHECKOUT
    }
}

