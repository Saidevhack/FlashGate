package com.flashgate.application.service;

import com.flashgate.application.port.in.SeatLockUseCase;
import com.flashgate.application.port.out.SeatLockPort;
import com.flashgate.application.port.out.WaitingRoomPort;
import com.flashgate.domain.seat.SeatConflictException;
import com.flashgate.domain.seat.SeatHold;
import com.flashgate.domain.seat.ShopperNotAdmittedException;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

/**
 * Application service enforcing active admission and atomic all-or-nothing seat locking.
 */
public class SeatLockService implements SeatLockUseCase {

    private static final long HOLD_TTL_MS = 600_000L;

    private final WaitingRoomPort waitingRoomPort;
    private final SeatLockPort seatLockPort;

    public SeatLockService(WaitingRoomPort waitingRoomPort, SeatLockPort seatLockPort) {
        this.waitingRoomPort = waitingRoomPort;
        this.seatLockPort = seatLockPort;
    }

    @Override
    public SeatHold lockSeats(Long eventId, Long userId, List<String> seatIds) {
        if (seatIds == null || seatIds.isEmpty()) {
            throw new IllegalArgumentException("At least one seatId is required");
        }

        long now = System.currentTimeMillis();
        Optional<Long> activeExpiry = waitingRoomPort.getActiveExpiry(eventId, userId);
        if (activeExpiry.isEmpty() || activeExpiry.get() <= now) {
            throw new ShopperNotAdmittedException(eventId);
        }

        String holdId = UUID.randomUUID().toString();
        long expiresAt = now + HOLD_TTL_MS;
        String payload = String.format(
                "{\"userId\":%d,\"eventId\":%d,\"seatIds\":[\"%s\"],\"expiresAt\":%d}",
                userId,
                eventId,
                String.join("\",\"", seatIds),
                expiresAt
        );

        boolean locked = seatLockPort.tryLockSeats(eventId, userId, holdId, seatIds, HOLD_TTL_MS, payload);
        if (!locked) {
            throw new SeatConflictException();
        }

        return new SeatHold(holdId, eventId, userId, seatIds, expiresAt);
    }
}

