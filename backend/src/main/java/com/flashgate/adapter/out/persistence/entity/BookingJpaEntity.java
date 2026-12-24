package com.flashgate.adapter.out.persistence.entity;

import com.flashgate.domain.booking.BookingStatus;
import jakarta.persistence.*;
import java.time.Instant;

/**
 * JPA entity mapped to the {@code bookings} table in PostgreSQL.
 */
@Entity
@Table(name = "bookings")
public class BookingJpaEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "user_id", nullable = false)
    private Long userId;

    @Column(name = "event_id", nullable = false)
    private Long eventId;

    @Column(name = "hold_id", nullable = false, unique = true, length = 64)
    private String holdId;

    @Column(name = "seat_ids", nullable = false, columnDefinition = "TEXT")
    private String seatIds;

    @Column(name = "total_amount_paise", nullable = false)
    private long totalAmountPaise;

    @Column(nullable = false, length = 3)
    private String currency = "INR";

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 32)
    private BookingStatus status = BookingStatus.PENDING;

    @Column(name = "gateway_order_id", length = 128)
    private String gatewayOrderId;

    @Column(name = "gateway_payment_id", length = 128)
    private String gatewayPaymentId;

    @Column(name = "failure_reason", columnDefinition = "TEXT")
    private String failureReason;

    @Column(name = "created_at", nullable = false, updatable = false)
    private Instant createdAt;

    @Column(name = "updated_at", nullable = false)
    private Instant updatedAt;

    protected BookingJpaEntity() {
    }

    public BookingJpaEntity(
            Long id,
            Long userId,
            Long eventId,
            String holdId,
            String seatIds,
            long totalAmountPaise,
            String currency,
            BookingStatus status,
            String gatewayOrderId,
            String gatewayPaymentId,
            String failureReason,
            Instant createdAt,
            Instant updatedAt
    ) {
        this.id = id;
        this.userId = userId;
        this.eventId = eventId;
        this.holdId = holdId;
        this.seatIds = seatIds;
        this.totalAmountPaise = totalAmountPaise;
        this.currency = currency;
        this.status = status;
        this.gatewayOrderId = gatewayOrderId;
        this.gatewayPaymentId = gatewayPaymentId;
        this.failureReason = failureReason;
        this.createdAt = createdAt;
        this.updatedAt = updatedAt;
    }

    public Long getId() { return id; }
    public Long getUserId() { return userId; }
    public Long getEventId() { return eventId; }
    public String getHoldId() { return holdId; }
    public String getSeatIds() { return seatIds; }
    public long getTotalAmountPaise() { return totalAmountPaise; }
    public String getCurrency() { return currency; }
    public BookingStatus getStatus() { return status; }
    public String getGatewayOrderId() { return gatewayOrderId; }
    public String getGatewayPaymentId() { return gatewayPaymentId; }
    public String getFailureReason() { return failureReason; }
    public Instant getCreatedAt() { return createdAt; }
    public Instant getUpdatedAt() { return updatedAt; }
}

