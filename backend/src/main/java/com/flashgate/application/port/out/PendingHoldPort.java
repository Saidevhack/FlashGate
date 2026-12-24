package com.flashgate.application.port.out;

import java.util.Optional;

/**
 * Outbound port checking whether a user already has an active checkout hold for an event.
 */
public interface PendingHoldPort {

    Optional<String> findActiveHoldId(Long eventId, Long userId);
}

