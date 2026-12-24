package com.flashgate.adapter.out.persistence.entity;

import jakarta.persistence.*;
import java.time.Instant;

/**
 * JPA entity mapped to {@code booked_seats} with {@code UNIQUE (event_id, seat_id)}
 * as the final database-level backstop against double-bookings.
 */
@Entity
@Table(
        name = "booked_seats",
        uniqueConstraints = @UniqueConstraint(name = "uq_event_seat", columnNames = {"event_id", "seat_id"})
)
public class BookedSeatJpaEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "booking_id", nullable = false)
    private Long bookingId;

    @Column(name = "event_id", nullable = false)
    private Long eventId;

    @Column(name = "seat_id", nullable = false, length = 32)
    private String seatId;

    @Column(name = "price_paise", nullable = false)
    private long pricePaise;

    @Column(name = "created_at", nullable = false, updatable = false)
    private Instant createdAt;

    protected BookedSeatJpaEntity() {
    }

    public BookedSeatJpaEntity(
            Long id,
            Long bookingId,
            Long eventId,
            String seatId,
            long pricePaise,
            Instant createdAt
    ) {
        this.id = id;
        this.bookingId = bookingId;
        this.eventId = eventId;
        this.seatId = seatId;
        this.pricePaise = pricePaise;
        this.createdAt = createdAt;
    }

    public Long getId() { return id; }
    public Long getBookingId() { return bookingId; }
    public Long getEventId() { return eventId; }
    public String getSeatId() { return seatId; }
    public long getPricePaise() { return pricePaise; }
    public Instant getCreatedAt() { return createdAt; }
}

