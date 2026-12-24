package com.flashgate.adapter.out.redis;

import com.flashgate.adapter.out.persistence.repository.SpringDataBookedSeatRepository;
import com.flashgate.application.port.out.SeatStatusPort;
import org.springframework.data.redis.core.HashOperations;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Component;

import java.time.Duration;
import java.util.Map;
import java.util.Set;

/**
 * Redis Hash adapter reading {@code seats:event:{eventId}} with stampede-safe hydration.
 */
@Component
public class RedisSeatStatusAdapter implements SeatStatusPort {

    private final StringRedisTemplate redisTemplate;
    private final SpringDataBookedSeatRepository bookedSeatRepository;

    public RedisSeatStatusAdapter(
            StringRedisTemplate redisTemplate,
            SpringDataBookedSeatRepository bookedSeatRepository
    ) {
        this.redisTemplate = redisTemplate;
        this.bookedSeatRepository = bookedSeatRepository;
    }

    static String seatsKey(Long eventId) {
        return "seats:event:" + eventId;
    }

    private static String readyKey(Long eventId) {
        return "seats:ready:event:" + eventId;
    }

    private static String hydrateLockKey(Long eventId) {
        return "hydrate:lock:" + eventId;
    }

    @Override
    public boolean isReady(Long eventId) {
        return Boolean.TRUE.equals(redisTemplate.hasKey(readyKey(eventId)));
    }

    @Override
    public boolean tryAcquireHydrationLock(Long eventId) {
        return Boolean.TRUE.equals(
                redisTemplate.opsForValue().setIfAbsent(hydrateLockKey(eventId), "1", Duration.ofSeconds(15))
        );
    }

    @Override
    public Map<String, String> getRawSeatStates(Long eventId) {
        HashOperations<String, String, String> ops = redisTemplate.opsForHash();
        return ops.entries(seatsKey(eventId));
    }

    @Override
    public void repopulateSeats(Long eventId, Map<String, String> seatStates) {
        if (!seatStates.isEmpty()) {
            redisTemplate.opsForHash().putAll(seatsKey(eventId), seatStates);
        }
        redisTemplate.opsForValue().set(readyKey(eventId), "1");
    }

    @Override
    public Set<String> findBookedSeatIds(Long eventId) {
        return bookedSeatRepository.findBookedSeatIdsByEventId(eventId);
    }
}
