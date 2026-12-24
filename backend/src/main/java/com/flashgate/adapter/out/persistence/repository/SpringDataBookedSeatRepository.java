package com.flashgate.adapter.out.persistence.repository;

import com.flashgate.adapter.out.persistence.entity.BookedSeatJpaEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import java.util.Set;

/**
 * Spring Data JPA repository for {@link BookedSeatJpaEntity}.
 */
public interface SpringDataBookedSeatRepository extends JpaRepository<BookedSeatJpaEntity, Long> {

    @Query("SELECT b.seatId FROM BookedSeatJpaEntity b WHERE b.eventId = :eventId")
    Set<String> findBookedSeatIdsByEventId(Long eventId);
}
