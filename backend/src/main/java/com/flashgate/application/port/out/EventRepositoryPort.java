package com.flashgate.application.port.out;

import com.flashgate.domain.event.Event;

import java.time.Instant;
import java.util.List;
import java.util.Optional;

/**
 * Outbound port for persisting and querying {@link Event} domain records.
 */
public interface EventRepositoryPort {
    List<Event> findUpcomingOnSale(Instant after);
    Optional<Event> findById(Long id);
    boolean existsByScheduleKey(String scheduleKey);
    Event save(Event event);
}

