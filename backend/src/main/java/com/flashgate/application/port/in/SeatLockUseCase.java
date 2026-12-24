package com.flashgate.application.port.in;

import com.flashgate.domain.seat.SeatHold;

import java.util.List;

/**
 * Inbound port for atomically locking multiple seats for an admitted shopper.
 */
public interface SeatLockUseCase {
    SeatHold lockSeats(Long eventId, Long userId, List<String> seatIds);
}

