package com.flashgate.adapter.in.web;

import com.flashgate.application.port.in.EventUseCase;
import com.flashgate.application.port.in.EventUseCase.EventLayoutResult;
import com.flashgate.domain.event.Event;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.NoSuchElementException;

/**
 * Inbound REST adapter exposing event listing and static venue layout endpoints.
 */
@RestController
@RequestMapping("/api/v1/events")
public class EventController {

    private final EventUseCase eventUseCase;

    public EventController(EventUseCase eventUseCase) {
        this.eventUseCase = eventUseCase;
    }

    @GetMapping
    public ResponseEntity<List<Event>> listUpcomingEvents() {
        return ResponseEntity.ok(eventUseCase.listUpcomingEvents());
    }

    @GetMapping("/{eventId}/layout")
    public ResponseEntity<EventLayoutResult> getEventLayout(@PathVariable Long eventId) {
        return ResponseEntity.ok(eventUseCase.getEventLayout(eventId));
    }

    @ExceptionHandler(NoSuchElementException.class)
    public ResponseEntity<Void> handleNotFound() {
        return ResponseEntity.status(HttpStatus.NOT_FOUND).build();
    }
}

