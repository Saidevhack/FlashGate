package com.flashgate.adapter.in.web;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.flashgate.adapter.out.persistence.entity.BookedSeatJpaEntity;
import com.flashgate.adapter.out.persistence.entity.BookingJpaEntity;
import com.flashgate.adapter.out.persistence.entity.OutboxEventJpaEntity;
import com.flashgate.adapter.out.persistence.repository.SpringDataBookedSeatRepository;
import com.flashgate.adapter.out.persistence.repository.SpringDataBookingRepository;
import com.flashgate.adapter.out.persistence.repository.SpringDataOutboxEventRepository;
import com.flashgate.application.port.out.VenueSeatRepositoryPort;
import com.flashgate.application.port.out.WaitingRoomPort;
import com.flashgate.domain.booking.BookingStatus;
import com.flashgate.domain.event.VenueSeat;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.*;

import java.time.Instant;
import java.util.*;

/**
 * Inbound REST adapter for checkout initiation and simulated payment confirmation.
 */
@RestController
@RequestMapping("/api/v1/bookings")
public class BookingController {

    private final StringRedisTemplate redisTemplate;
    private final WaitingRoomPort waitingRoomPort;
    private final VenueSeatRepositoryPort venueSeatRepository;
    private final SpringDataBookingRepository bookingRepository;
    private final SpringDataBookedSeatRepository bookedSeatRepository;
    private final SpringDataOutboxEventRepository outboxRepository;
    private final ObjectMapper objectMapper = new ObjectMapper().findAndRegisterModules();

    public BookingController(
            StringRedisTemplate redisTemplate,
            WaitingRoomPort waitingRoomPort,
            VenueSeatRepositoryPort venueSeatRepository,
            SpringDataBookingRepository bookingRepository,
            SpringDataBookedSeatRepository bookedSeatRepository,
            SpringDataOutboxEventRepository outboxRepository
    ) {
        this.redisTemplate = redisTemplate;
        this.waitingRoomPort = waitingRoomPort;
        this.venueSeatRepository = venueSeatRepository;
        this.bookingRepository = bookingRepository;
        this.bookedSeatRepository = bookedSeatRepository;
        this.outboxRepository = outboxRepository;
    }

    @PostMapping("/checkout")
    @Transactional
    public ResponseEntity<?> checkout(
            @AuthenticationPrincipal String userIdStr,
            @RequestBody CheckoutRequest request
    ) throws Exception {
        Long userId = Long.parseLong(userIdStr);

        Optional<BookingJpaEntity> existing = bookingRepository.findByHoldId(request.holdId());
        if (existing.isPresent()) {
            return ResponseEntity.ok(toResponse(existing.get()));
        }

        String holdJson = redisTemplate.opsForValue().get("hold:" + request.holdId());
        if (holdJson == null) {
            return ResponseEntity.status(HttpStatus.GONE).build();
        }

        JsonNode node = objectMapper.readTree(holdJson);
        Long holdUserId = node.get("userId").asLong();
        Long eventId = node.get("eventId").asLong();
        if (!holdUserId.equals(userId)) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN).build();
        }

        List<String> seatIds = new ArrayList<>();
        for (JsonNode s : node.get("seatIds")) {
            seatIds.add(s.asText());
        }

        Map<String, Long> priceMap = new HashMap<>();
        for (VenueSeat vs : venueSeatRepository.findByEventId(eventId)) {
            priceMap.put(vs.seatId(), vs.pricePaise());
        }
        long totalPaise = seatIds.stream().mapToLong(id -> priceMap.getOrDefault(id, 0L)).sum();

        waitingRoomPort.evictFromActive(eventId, userId);

        Instant now = Instant.now();
        BookingJpaEntity booking = bookingRepository.save(new BookingJpaEntity(
                null,
                userId,
                eventId,
                request.holdId(),
                objectMapper.writeValueAsString(seatIds),
                totalPaise,
                "INR",
                BookingStatus.PENDING,
                "booking_" + request.holdId(),
                null,
                null,
                now,
                now
        ));

        return ResponseEntity.ok(toResponse(booking));
    }

    @PostMapping("/{bookingId}/confirm")
    @Transactional
    public ResponseEntity<?> confirmSimulatedPayment(
            @PathVariable Long bookingId,
            @AuthenticationPrincipal String userIdStr
    ) throws Exception {
        Long userId = Long.parseLong(userIdStr);
        BookingJpaEntity booking = bookingRepository.findById(bookingId)
                .orElse(null);
        if (booking == null) {
            return ResponseEntity.notFound().build();
        }
        if (!booking.getUserId().equals(userId)) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN).build();
        }
        if (booking.getStatus() == BookingStatus.CONFIRMED) {
            return ResponseEntity.ok(toResponse(booking));
        }

        List<String> seatIds = List.of(objectMapper.readValue(booking.getSeatIds(), String[].class));
        Map<String, Long> priceMap = new HashMap<>();
        for (VenueSeat vs : venueSeatRepository.findByEventId(booking.getEventId())) {
            priceMap.put(vs.seatId(), vs.pricePaise());
        }

        Instant now = Instant.now();
        try {
            for (String seatId : seatIds) {
                bookedSeatRepository.save(new BookedSeatJpaEntity(
                        null,
                        booking.getId(),
                        booking.getEventId(),
                        seatId,
                        priceMap.getOrDefault(seatId, 0L),
                        now
                ));
            }
        } catch (DataIntegrityViolationException ex) {
            return ResponseEntity.status(HttpStatus.CONFLICT).build();
        }

        BookingJpaEntity confirmed = bookingRepository.save(new BookingJpaEntity(
                booking.getId(),
                booking.getUserId(),
                booking.getEventId(),
                booking.getHoldId(),
                booking.getSeatIds(),
                booking.getTotalAmountPaise(),
                booking.getCurrency(),
                BookingStatus.CONFIRMED,
                booking.getGatewayOrderId(),
                "pay_sim_" + booking.getId(),
                null,
                booking.getCreatedAt(),
                now
        ));

        outboxRepository.save(new OutboxEventJpaEntity(
                null,
                "Booking",
                String.valueOf(confirmed.getId()),
                "BookingConfirmedEvent",
                objectMapper.writeValueAsString(Map.of(
                        "bookingId", confirmed.getId(),
                        "eventId", confirmed.getEventId(),
                        "seatIds", seatIds
                )),
                "PENDING",
                now,
                null
        ));

        String seatsKey = "seats:event:" + booking.getEventId();
        for (String seatId : seatIds) {
            redisTemplate.opsForHash().put(seatsKey, seatId, "BOOKED");
        }
        redisTemplate.delete("hold:" + booking.getHoldId());

        return ResponseEntity.ok(toResponse(confirmed));
    }

    @PostMapping("/{bookingId}/cancel")
    @Transactional
    public ResponseEntity<?> cancelPendingBooking(
            @PathVariable Long bookingId,
            @AuthenticationPrincipal String userIdStr
    ) throws Exception {
        Long userId = Long.parseLong(userIdStr);
        BookingJpaEntity booking = bookingRepository.findById(bookingId).orElse(null);
        if (booking == null) {
            return ResponseEntity.notFound().build();
        }
        if (!booking.getUserId().equals(userId)) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN).build();
        }
        if (booking.getStatus() == BookingStatus.CONFIRMED) {
            return ResponseEntity.status(HttpStatus.CONFLICT).build();
        }
        if (booking.getStatus() != BookingStatus.PENDING) {
            return ResponseEntity.ok(toResponse(booking));
        }

        List<String> seatIds = List.of(objectMapper.readValue(booking.getSeatIds(), String[].class));
        String expectedHoldVal = "HELD:" + userId + ":" + booking.getHoldId();
        String seatsKey = "seats:event:" + booking.getEventId();
        for (String seatId : seatIds) {
            Object current = redisTemplate.opsForHash().get(seatsKey, seatId);
            if (expectedHoldVal.equals(current)) {
                redisTemplate.opsForHash().put(seatsKey, seatId, "AVAILABLE");
            }
        }
        redisTemplate.delete("hold:" + booking.getHoldId());

        Instant now = Instant.now();
        BookingJpaEntity released = bookingRepository.save(new BookingJpaEntity(
                booking.getId(),
                booking.getUserId(),
                booking.getEventId(),
                booking.getHoldId(),
                booking.getSeatIds(),
                booking.getTotalAmountPaise(),
                booking.getCurrency(),
                BookingStatus.EXPIRED,
                booking.getGatewayOrderId(),
                booking.getGatewayPaymentId(),
                "USER_CHANGED_SEATS",
                booking.getCreatedAt(),
                now
        ));

        return ResponseEntity.ok(toResponse(released));
    }

    private CheckoutResponse toResponse(BookingJpaEntity b) {
        return new CheckoutResponse(
                b.getId(),
                b.getHoldId(),
                b.getEventId(),
                b.getSeatIds(),
                b.getTotalAmountPaise(),
                b.getCurrency(),
                b.getStatus().name()
        );
    }

    public record CheckoutRequest(String holdId) {}

    public record CheckoutResponse(
            Long bookingId,
            String holdId,
            Long eventId,
            String seatIds,
            long totalAmountPaise,
            String currency,
            String status
    ) {}
}

