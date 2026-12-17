package com.flashgate.domain.event;

/**
 * Pure domain model representing a physical seat in an event's venue layout.
 */
public record VenueSeat(
        Long id,
        Long eventId,
        String seatId,
        String rowLabel,
        int seatNumber,
        String tier,
        long pricePaise
) {
}

