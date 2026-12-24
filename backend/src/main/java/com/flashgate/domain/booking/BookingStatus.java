package com.flashgate.domain.booking;

/**
 * Lifecycle status of a durable booking record.
 */
public enum BookingStatus {
    PENDING,
    CONFIRMED,
    FAILED,
    EXPIRED,
    REFUND_REQUIRED,
    REFUNDED
}

