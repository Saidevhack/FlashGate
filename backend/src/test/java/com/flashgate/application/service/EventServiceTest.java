package com.flashgate.application.service;

import com.flashgate.application.port.in.EventUseCase.EventLayoutResult;
import com.flashgate.application.port.out.EventRepositoryPort;
import com.flashgate.application.port.out.LayoutCachePort;
import com.flashgate.application.port.out.VenueSeatRepositoryPort;
import com.flashgate.domain.event.Event;
import com.flashgate.domain.event.EventStatus;
import com.flashgate.domain.event.VenueSeat;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.time.Instant;
import java.util.List;
import java.util.NoSuchElementException;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;

class EventServiceTest {

    private EventService eventService;

    @BeforeEach
    void setUp() {
        Event sampleEvent = new Event(
                1L,
                "Deccan Storm — Telugu (IMAX 2D)",
                "AMB Cinemas: Gachibowli — Screen 1",
                Instant.now().plusSeconds(3600),
                "DECCAN_STORM_2026-12-17_1830",
                500,
                EventStatus.ON_SALE,
                Instant.now()
        );

        EventRepositoryPort eventRepo = new EventRepositoryPort() {
            @Override
            public List<Event> findUpcomingOnSale(Instant after) {
                return List.of(sampleEvent);
            }

            @Override
            public Optional<Event> findById(Long id) {
                return id.equals(1L) ? Optional.of(sampleEvent) : Optional.empty();
            }

            @Override
            public boolean existsByScheduleKey(String scheduleKey) {
                return false;
            }

            @Override
            public Event save(Event event) {
                return event;
            }
        };

        VenueSeatRepositoryPort seatRepo = new VenueSeatRepositoryPort() {
            @Override
            public List<VenueSeat> findByEventId(Long eventId) {
                return List.of(new VenueSeat(1L, eventId, "A1", "A", 1, "NORMAL", 15000L));
            }

            @Override
            public List<VenueSeat> saveAll(List<VenueSeat> seats) {
                return seats;
            }
        };

        LayoutCachePort cache = new LayoutCachePort() {
            @Override
            public Optional<EventLayoutResult> getLayout(Long eventId) {
                return Optional.empty();
            }

            @Override
            public void putLayout(Long eventId, EventLayoutResult layout) {
            }
        };

        eventService = new EventService(eventRepo, seatRepo, cache);
    }

    @Test
    void listUpcomingEventsReturnsOnSaleEvents() {
        List<Event> events = eventService.listUpcomingEvents();
        assertEquals(1, events.size());
        assertEquals("Deccan Storm — Telugu (IMAX 2D)", events.get(0).title());
    }

    @Test
    void getEventLayoutReturnsEventAndSeats() {
        EventLayoutResult layout = eventService.getEventLayout(1L);
        assertEquals(1L, layout.event().id());
        assertEquals(1, layout.seats().size());
        assertEquals("A1", layout.seats().get(0).seatId());
    }

    @Test
    void getEventLayoutThrowsWhenEventNotFound() {
        assertThrows(NoSuchElementException.class, () -> eventService.getEventLayout(99L));
    }
}

