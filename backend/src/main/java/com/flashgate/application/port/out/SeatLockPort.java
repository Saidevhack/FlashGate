package com.flashgate.application.port.out;

import java.util.List;

/**
 * Outbound port for atomic all-or-nothing multi-seat locking.
 */
public interface SeatLockPort {
    boolean tryLockSeats(
            Long eventId,
            Long userId,
            String holdId,
            List<String> seatIds,
            long ttlMs,
            String holdPayloadJson
    );
}

