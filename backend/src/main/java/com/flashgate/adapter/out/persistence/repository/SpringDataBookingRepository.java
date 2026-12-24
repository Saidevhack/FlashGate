package com.flashgate.adapter.out.persistence.repository;

import com.flashgate.adapter.out.persistence.entity.BookingJpaEntity;
import com.flashgate.domain.booking.BookingStatus;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

/**
 * Spring Data JPA repository for {@link BookingJpaEntity}.
 */
public interface SpringDataBookingRepository extends JpaRepository<BookingJpaEntity, Long> {
    Optional<BookingJpaEntity> findByHoldId(String holdId);

    Optional<BookingJpaEntity> findFirstByEventIdAndUserIdAndStatusOrderByCreatedAtDesc(
            Long eventId,
            Long userId,
            BookingStatus status
    );
}

