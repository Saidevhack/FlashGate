package com.flashgate.adapter.out.persistence.entity;

import jakarta.persistence.*;

/**
 * JPA entity mapped to the {@code venue_seats} table in PostgreSQL.
 */
@Entity
@Table(
        name = "venue_seats",
        uniqueConstraints = @UniqueConstraint(name = "uq_venue_event_seat", columnNames = {"event_id", "seat_id"}),
        indexes = @Index(name = "idx_venue_seats_event_id", columnList = "event_id")
)
public class VenueSeatJpaEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "event_id", nullable = false)
    private Long eventId;

    @Column(name = "seat_id", nullable = false, length = 32)
    private String seatId;

    @Column(name = "row_label", nullable = false, length = 16)
    private String rowLabel;

    @Column(name = "seat_number", nullable = false)
    private int seatNumber;

    @Column(nullable = false, length = 32)
    private String tier;

    @Column(name = "price_paise", nullable = false)
    private long pricePaise;

    protected VenueSeatJpaEntity() {
    }

    public VenueSeatJpaEntity(
            Long id,
            Long eventId,
            String seatId,
            String rowLabel,
            int seatNumber,
            String tier,
            long pricePaise
    ) {
        this.id = id;
        this.eventId = eventId;
        this.seatId = seatId;
        this.rowLabel = rowLabel;
        this.seatNumber = seatNumber;
        this.tier = tier;
        this.pricePaise = pricePaise;
    }

    public Long getId() { return id; }
    public Long getEventId() { return eventId; }
    public String getSeatId() { return seatId; }
    public String getRowLabel() { return rowLabel; }
    public int getSeatNumber() { return seatNumber; }
    public String getTier() { return tier; }
    public long getPricePaise() { return pricePaise; }
}

