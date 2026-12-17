package com.flashgate.application.port.out;

import java.util.List;
import java.util.Optional;

/**
 * Outbound port for per-showtime virtual waiting room and active shopper room state.
 */
public interface WaitingRoomPort {

    Optional<Long> getActiveExpiry(Long eventId, Long userId);

    Optional<Long> getQueueRank(Long eventId, Long userId);

    void enqueueIfAbsent(Long eventId, Long userId, long scoreEpochMs);

    void evictFromActive(Long eventId, Long userId);

    long activeCount(Long eventId);

    List<Long> popNextBatch(Long eventId, int count);

    void admitUser(Long eventId, Long userId, long expiresAtEpochMs);

    void evictExpiredActive(Long eventId, long nowEpochMs);
}

