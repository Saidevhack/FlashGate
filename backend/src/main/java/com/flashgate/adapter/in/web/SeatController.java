package com.flashgate.adapter.in.web;

import com.flashgate.application.port.in.SeatLockUseCase;
import com.flashgate.application.port.in.SeatStatusUseCase;
import com.flashgate.domain.seat.RedisHydratingException;
import com.flashgate.domain.seat.SeatConflictException;
import com.flashgate.domain.seat.SeatHold;
import com.flashgate.domain.seat.SeatMask;
import com.flashgate.domain.seat.ShopperNotAdmittedException;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

/**
 * Inbound REST adapter exposing live seat availability and atomic seat locking.
 */
@RestController
@RequestMapping("/api/v1/events/{eventId}/seats")
public class SeatController {

    private final SeatStatusUseCase seatStatusUseCase;
    private final SeatLockUseCase seatLockUseCase;
    private final String retryAfterSeconds;

    public SeatController(
            SeatStatusUseCase seatStatusUseCase,
            SeatLockUseCase seatLockUseCase,
            @Value("${seats.hydrate-retry-after-seconds}") String retryAfterSeconds
    ) {
        this.seatStatusUseCase = seatStatusUseCase;
        this.seatLockUseCase = seatLockUseCase;
        this.retryAfterSeconds = retryAfterSeconds;
    }

    @GetMapping("/status")
    public ResponseEntity<Map<String, SeatMask>> getLiveSeatStatuses(
            @PathVariable Long eventId,
            @AuthenticationPrincipal String userId
    ) {
        return ResponseEntity.ok(seatStatusUseCase.getLiveSeatStatuses(eventId, Long.parseLong(userId)));
    }

    @PostMapping("/lock")
    public ResponseEntity<SeatHold> lockSeats(
            @PathVariable Long eventId,
            @AuthenticationPrincipal String userId,
            @RequestBody LockSeatsRequest request
    ) {
        SeatHold hold = seatLockUseCase.lockSeats(eventId, Long.parseLong(userId), request.seatIds());
        return ResponseEntity.ok(hold);
    }

    @ExceptionHandler(ShopperNotAdmittedException.class)
    public ResponseEntity<Void> handleNotAdmitted() {
        return ResponseEntity.status(HttpStatus.FORBIDDEN).build();
    }

    @ExceptionHandler(SeatConflictException.class)
    public ResponseEntity<Void> handleSeatConflict() {
        return ResponseEntity.status(HttpStatus.CONFLICT).build();
    }

    @ExceptionHandler(RedisHydratingException.class)
    public ResponseEntity<Void> handleHydrating() {
        return ResponseEntity.status(HttpStatus.SERVICE_UNAVAILABLE)
                .header("Retry-After", retryAfterSeconds)
                .build();
    }

    public record LockSeatsRequest(List<String> seatIds) {}
}
