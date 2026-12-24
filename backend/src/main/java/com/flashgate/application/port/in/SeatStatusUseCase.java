package com.flashgate.application.port.in;

import com.flashgate.domain.seat.SeatMask;

import java.util.Map;

/**
 * Inbound port for reading sanitized live seat availability masks.
 */
public interface SeatStatusUseCase {
    Map<String, SeatMask> getLiveSeatStatuses(Long eventId, Long userId);
}

