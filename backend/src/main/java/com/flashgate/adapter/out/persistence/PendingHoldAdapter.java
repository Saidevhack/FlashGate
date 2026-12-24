package com.flashgate.adapter.out.persistence;

import com.flashgate.adapter.out.persistence.repository.SpringDataBookingRepository;
import com.flashgate.application.port.out.PendingHoldPort;
import com.flashgate.domain.booking.BookingStatus;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Component;

import java.util.Optional;

/**
 * Outbound adapter checking PostgreSQL for a PENDING booking whose Redis hold is still alive.
 */
@Component
public class PendingHoldAdapter implements PendingHoldPort {

    private final SpringDataBookingRepository bookingRepository;
    private final StringRedisTemplate redisTemplate;

    public PendingHoldAdapter(
            SpringDataBookingRepository bookingRepository,
            StringRedisTemplate redisTemplate
    ) {
        this.bookingRepository = bookingRepository;
        this.redisTemplate = redisTemplate;
    }

    @Override
    public Optional<String> findActiveHoldId(Long eventId, Long userId) {
        return bookingRepository
                .findFirstByEventIdAndUserIdAndStatusOrderByCreatedAtDesc(eventId, userId, BookingStatus.PENDING)
                .map(booking -> booking.getHoldId())
                .filter(holdId -> Boolean.TRUE.equals(redisTemplate.hasKey("hold:" + holdId)));
    }
}

