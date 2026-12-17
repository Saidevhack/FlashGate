package com.flashgate.domain.event;

import java.time.Instant;

/**
 * Pure domain model representing a scheduled FlashGate show/event.
 */
public record Event(
        Long id,
        String title,
        String venueName,
        Instant startsAt,
        String scheduleKey,
        int maxActiveShoppers,
        EventStatus status,
        Instant createdAt
) {
}

