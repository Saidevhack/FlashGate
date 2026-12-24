package com.flashgate.domain.seat;

import java.util.List;

/**
 * Pure domain model representing an atomic multi-seat hold.
 */
public record SeatHold(
        String holdId,
        Long eventId,
        Long userId,
        List<String> seatIds,
        long expiresAtEpochMs
) {
}

