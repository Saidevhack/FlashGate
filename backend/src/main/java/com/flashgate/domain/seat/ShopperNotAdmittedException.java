package com.flashgate.domain.seat;

/**
 * Thrown when a shopper accesses seat-map APIs without an active waiting-room admission.
 */
public class ShopperNotAdmittedException extends RuntimeException {
    public ShopperNotAdmittedException(Long eventId) {
        super("Active waiting room admission required for event: " + eventId);
    }
}

