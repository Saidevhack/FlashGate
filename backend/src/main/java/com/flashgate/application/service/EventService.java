package com.flashgate.application.service;

import com.flashgate.application.port.in.EventUseCase;
import com.flashgate.application.port.out.EventRepositoryPort;
import com.flashgate.application.port.out.VenueSeatRepositoryPort;
import com.flashgate.domain.event.Event;
import com.flashgate.domain.event.VenueSeat;

import java.time.Instant;
import java.util.List;
import java.util.NoSuchElementException;

/**
 * Application service implementing {@link EventUseCase} without framework dependencies.
 */
public class EventService implements EventUseCase {

    private final EventRepositoryPort eventRepository;
    private final VenueSeatRepositoryPort venueSeatRepository;

    public EventService(
            EventRepositoryPort eventRepository,
            VenueSeatRepositoryPort venueSeatRepository
    ) {
        this.eventRepository = eventRepository;
        this.venueSeatRepository = venueSeatRepository;
    }

    @Override
    public List<Event> listUpcomingEvents() {
        return eventRepository.findUpcomingOnSale(Instant.now());
    }

    @Override
    public EventLayoutResult getEventLayout(Long eventId) {
        Event event = eventRepository.findById(eventId)
                .orElseThrow(() -> new NoSuchElementException("Event not found: " + eventId));
        List<VenueSeat> seats = venueSeatRepository.findByEventId(eventId);
        return new EventLayoutResult(event, seats);
    }
}

