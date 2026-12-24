package com.flashgate.application.service;

import com.flashgate.application.port.in.SeatStatusUseCase;
import com.flashgate.application.port.out.SeatStatusPort;
import com.flashgate.application.port.out.VenueSeatRepositoryPort;
import com.flashgate.application.port.out.WaitingRoomPort;
import com.flashgate.domain.event.VenueSeat;
import com.flashgate.domain.seat.RedisHydratingException;
import com.flashgate.domain.seat.SeatMask;
import com.flashgate.domain.seat.ShopperNotAdmittedException;

import java.util.*;

/**
 * Application service verifying active admission, stampede-safe Redis hydration,
 * and sanitizing Redis seat states.
 */
public class SeatStatusService implements SeatStatusUseCase {

    private final WaitingRoomPort waitingRoomPort;
    private final SeatStatusPort seatStatusPort;
    private final VenueSeatRepositoryPort venueSeatRepository;

    public SeatStatusService(
            WaitingRoomPort waitingRoomPort,
            SeatStatusPort seatStatusPort,
            VenueSeatRepositoryPort venueSeatRepository
    ) {
        this.waitingRoomPort = waitingRoomPort;
        this.seatStatusPort = seatStatusPort;
        this.venueSeatRepository = venueSeatRepository;
    }

    @Override
    public Map<String, SeatMask> getLiveSeatStatuses(Long eventId, Long userId) {
        long now = System.currentTimeMillis();
        Optional<Long> activeExpiry = waitingRoomPort.getActiveExpiry(eventId, userId);
        if (activeExpiry.isEmpty() || activeExpiry.get() <= now) {
            throw new ShopperNotAdmittedException(eventId);
        }

        if (!seatStatusPort.isReady(eventId)) {
            if (!seatStatusPort.tryAcquireHydrationLock(eventId)) {
                throw new RedisHydratingException(eventId);
            }
            Set<String> booked = seatStatusPort.findBookedSeatIds(eventId);
            List<VenueSeat> allSeats = venueSeatRepository.findByEventId(eventId);
            Map<String, String> hydrated = new HashMap<>(allSeats.size());
            for (VenueSeat seat : allSeats) {
                hydrated.put(seat.seatId(), booked.contains(seat.seatId()) ? "BOOKED" : "AVAILABLE");
            }
            seatStatusPort.repopulateSeats(eventId, hydrated);
        }

        Map<String, String> raw = seatStatusPort.getRawSeatStates(eventId);
        String userPrefix = "HELD:" + userId + ":";
        Map<String, SeatMask> sanitized = new LinkedHashMap<>(raw.size());
        for (Map.Entry<String, String> entry : raw.entrySet()) {
            String val = entry.getValue();
            if ("AVAILABLE".equals(val)) {
                sanitized.put(entry.getKey(), SeatMask.AVAILABLE);
            } else if ("BOOKED".equals(val)) {
                sanitized.put(entry.getKey(), SeatMask.BOOKED);
            } else if (val != null && val.startsWith(userPrefix)) {
                sanitized.put(entry.getKey(), SeatMask.SELECTED);
            } else {
                sanitized.put(entry.getKey(), SeatMask.HELD);
            }
        }
        return sanitized;
    }
}
