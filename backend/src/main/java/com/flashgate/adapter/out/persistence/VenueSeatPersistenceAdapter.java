package com.flashgate.adapter.out.persistence;

import com.flashgate.adapter.out.persistence.entity.VenueSeatJpaEntity;
import com.flashgate.adapter.out.persistence.repository.SpringDataVenueSeatRepository;
import com.flashgate.application.port.out.VenueSeatRepositoryPort;
import com.flashgate.domain.event.VenueSeat;
import org.springframework.stereotype.Repository;

import java.util.List;

/**
 * Outbound persistence adapter bridging {@link VenueSeatRepositoryPort} to Spring Data JPA.
 */
@Repository
public class VenueSeatPersistenceAdapter implements VenueSeatRepositoryPort {

    private final SpringDataVenueSeatRepository repository;

    public VenueSeatPersistenceAdapter(SpringDataVenueSeatRepository repository) {
        this.repository = repository;
    }

    @Override
    public List<VenueSeat> findByEventId(Long eventId) {
        return repository.findByEventIdOrderByRowLabelAscSeatNumberAsc(eventId)
                .stream()
                .map(this::toDomain)
                .toList();
    }

    @Override
    public List<VenueSeat> saveAll(List<VenueSeat> seats) {
        List<VenueSeatJpaEntity> entities = seats.stream()
                .map(s -> new VenueSeatJpaEntity(
                        s.id(),
                        s.eventId(),
                        s.seatId(),
                        s.rowLabel(),
                        s.seatNumber(),
                        s.tier(),
                        s.pricePaise()
                ))
                .toList();
        return repository.saveAll(entities).stream().map(this::toDomain).toList();
    }

    private VenueSeat toDomain(VenueSeatJpaEntity entity) {
        return new VenueSeat(
                entity.getId(),
                entity.getEventId(),
                entity.getSeatId(),
                entity.getRowLabel(),
                entity.getSeatNumber(),
                entity.getTier(),
                entity.getPricePaise()
        );
    }
}

