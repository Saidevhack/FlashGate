package com.flashgate.application.port.in;

import com.flashgate.domain.event.Event;
import com.flashgate.domain.event.VenueSeat;

import java.util.List;

/**
 * Inbound port for querying upcoming events and their static seat layouts.
 */
public interface EventUseCase {

    List<Event> listUpcomingEvents();

    EventLayoutResult getEventLayout(Long eventId);

    record EventLayoutResult(Event event, List<VenueSeat> seats) {}
}

