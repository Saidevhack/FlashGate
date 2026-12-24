package com.flashgate.application.port.out;

import java.util.Map;
import java.util.Set;

/**
 * Outbound port for reading and hydrating live seat states in Redis.
 */
public interface SeatStatusPort {
    boolean isReady(Long eventId);
    boolean tryAcquireHydrationLock(Long eventId);
    Map<String, String> getRawSeatStates(Long eventId);
    void repopulateSeats(Long eventId, Map<String, String> seatStates);
    Set<String> findBookedSeatIds(Long eventId);
}
