package com.flashgate.adapter.out.persistence.repository;

import com.flashgate.adapter.out.persistence.entity.VenueSeatJpaEntity;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

/**
 * Spring Data JPA repository for {@link VenueSeatJpaEntity}.
 */
public interface SpringDataVenueSeatRepository extends JpaRepository<VenueSeatJpaEntity, Long> {
    List<VenueSeatJpaEntity> findByEventIdOrderByRowLabelAscSeatNumberAsc(Long eventId);
}

