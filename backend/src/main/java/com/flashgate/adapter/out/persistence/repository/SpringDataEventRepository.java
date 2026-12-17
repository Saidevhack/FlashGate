package com.flashgate.adapter.out.persistence.repository;

import com.flashgate.adapter.out.persistence.entity.EventJpaEntity;
import com.flashgate.domain.event.EventStatus;
import org.springframework.data.jpa.repository.JpaRepository;

import java.time.Instant;
import java.util.List;

/**
 * Spring Data JPA repository for {@link EventJpaEntity}.
 */
public interface SpringDataEventRepository extends JpaRepository<EventJpaEntity, Long> {
    List<EventJpaEntity> findByStatusAndStartsAtAfterOrderByStartsAtAsc(EventStatus status, Instant after);
    boolean existsByScheduleKey(String scheduleKey);
}

