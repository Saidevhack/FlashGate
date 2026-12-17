package com.flashgate.adapter.out.persistence;

import com.flashgate.adapter.out.persistence.entity.EventJpaEntity;
import com.flashgate.adapter.out.persistence.repository.SpringDataEventRepository;
import com.flashgate.application.port.out.EventRepositoryPort;
import com.flashgate.domain.event.Event;
import com.flashgate.domain.event.EventStatus;
import org.springframework.stereotype.Repository;

import java.time.Instant;
import java.util.List;
import java.util.Optional;

/**
 * Outbound persistence adapter bridging {@link EventRepositoryPort} to Spring Data JPA.
 */
@Repository
public class EventPersistenceAdapter implements EventRepositoryPort {

    private final SpringDataEventRepository repository;

    public EventPersistenceAdapter(SpringDataEventRepository repository) {
        this.repository = repository;
    }

    @Override
    public List<Event> findUpcomingOnSale(Instant after) {
        return repository.findByStatusAndStartsAtAfterOrderByStartsAtAsc(EventStatus.ON_SALE, after)
                .stream()
                .map(this::toDomain)
                .toList();
    }

    @Override
    public Optional<Event> findById(Long id) {
        return repository.findById(id).map(this::toDomain);
    }

    @Override
    public boolean existsByScheduleKey(String scheduleKey) {
        return repository.existsByScheduleKey(scheduleKey);
    }

    @Override
    public Event save(Event event) {
        EventJpaEntity entity = new EventJpaEntity(
                event.id(),
                event.title(),
                event.venueName(),
                event.startsAt(),
                event.scheduleKey(),
                event.maxActiveShoppers(),
                event.status(),
                event.createdAt()
        );
        return toDomain(repository.save(entity));
    }

    private Event toDomain(EventJpaEntity entity) {
        return new Event(
                entity.getId(),
                entity.getTitle(),
                entity.getVenueName(),
                entity.getStartsAt(),
                entity.getScheduleKey(),
                entity.getMaxActiveShoppers(),
                entity.getStatus(),
                entity.getCreatedAt()
        );
    }
}

