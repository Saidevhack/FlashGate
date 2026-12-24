package com.flashgate.domain.seat;

/**
 * Thrown when one or more requested seats are no longer {@code AVAILABLE}.
 */
public class SeatConflictException extends RuntimeException {
    public SeatConflictException() {
        super("One or more selected seats are already held or booked");
    }
}

