package com.flashgate.adapter.out.persistence.entity;

import com.flashgate.domain.event.EventStatus;
import jakarta.persistence.*;
import java.time.Instant;

/**
 * JPA entity mapped to the {@code events} table in PostgreSQL.
 */
@Entity
@Table(name = "events", indexes = {
        @Index(name = "idx_events_status_starts_at", columnList = "status, starts_at")
})
public class EventJpaEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, length = 200)
    private String title;

    @Column(name = "venue_name", nullable = false, length = 150)
    private String venueName;

    @Column(name = "starts_at", nullable = false)
    private Instant startsAt;

    @Column(name = "schedule_key", unique = true, length = 64)
    private String scheduleKey;

    @Column(name = "max_active_shoppers", nullable = false)
    private int maxActiveShoppers = 500;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 24)
    private EventStatus status = EventStatus.ON_SALE;

    @Column(name = "created_at", nullable = false, updatable = false)
    private Instant createdAt;

    protected EventJpaEntity() {
    }

    public EventJpaEntity(
            Long id,
            String title,
            String venueName,
            Instant startsAt,
            String scheduleKey,
            int maxActiveShoppers,
            EventStatus status,
            Instant createdAt
    ) {
        this.id = id;
        this.title = title;
        this.venueName = venueName;
        this.startsAt = startsAt;
        this.scheduleKey = scheduleKey;
        this.maxActiveShoppers = maxActiveShoppers;
        this.status = status;
        this.createdAt = createdAt;
    }

    public Long getId() { return id; }
    public String getTitle() { return title; }
    public String getVenueName() { return venueName; }
    public Instant getStartsAt() { return startsAt; }
    public String getScheduleKey() { return scheduleKey; }
    public int getMaxActiveShoppers() { return maxActiveShoppers; }
    public EventStatus getStatus() { return status; }
    public Instant getCreatedAt() { return createdAt; }
}

