package com.flashgate.adapter.out.redis;

import com.flashgate.application.port.out.WaitingRoomPort;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.data.redis.core.ZSetOperations.TypedTuple;
import org.springframework.stereotype.Component;

import java.util.Collections;
import java.util.List;
import java.util.Optional;
import java.util.Set;

/**
 * Redis ZSET adapter implementing per-showtime isolation via
 * {@code queue:event:{eventId}} and {@code active:event:{eventId}}.
 */
@Component
public class RedisWaitingRoomAdapter implements WaitingRoomPort {

    private final StringRedisTemplate redisTemplate;

    public RedisWaitingRoomAdapter(StringRedisTemplate redisTemplate) {
        this.redisTemplate = redisTemplate;
    }

    static String queueKey(Long eventId) {
        return "queue:event:" + eventId;
    }

    static String activeKey(Long eventId) {
        return "active:event:" + eventId;
    }

    @Override
    public Optional<Long> getActiveExpiry(Long eventId, Long userId) {
        Double score = redisTemplate.opsForZSet().score(activeKey(eventId), String.valueOf(userId));
        return Optional.ofNullable(score).map(Double::longValue);
    }

    @Override
    public Optional<Long> getQueueRank(Long eventId, Long userId) {
        Long rank = redisTemplate.opsForZSet().rank(queueKey(eventId), String.valueOf(userId));
        return Optional.ofNullable(rank);
    }

    @Override
    public void enqueueIfAbsent(Long eventId, Long userId, long scoreEpochMs) {
        redisTemplate.opsForZSet().addIfAbsent(queueKey(eventId), String.valueOf(userId), scoreEpochMs);
    }

    @Override
    public void evictFromActive(Long eventId, Long userId) {
        redisTemplate.opsForZSet().remove(activeKey(eventId), String.valueOf(userId));
    }

    @Override
    public long activeCount(Long eventId) {
        Long count = redisTemplate.opsForZSet().zCard(activeKey(eventId));
        return count != null ? count : 0L;
    }

    @Override
    public List<Long> popNextBatch(Long eventId, int count) {
        if (count <= 0) {
            return Collections.emptyList();
        }
        Set<TypedTuple<String>> popped = redisTemplate.opsForZSet().popMin(queueKey(eventId), count);
        if (popped == null || popped.isEmpty()) {
            return Collections.emptyList();
        }
        return popped.stream()
                .map(TypedTuple::getValue)
                .filter(v -> v != null)
                .map(Long::valueOf)
                .toList();
    }

    @Override
    public void admitUser(Long eventId, Long userId, long expiresAtEpochMs) {
        redisTemplate.opsForZSet().add(activeKey(eventId), String.valueOf(userId), expiresAtEpochMs);
    }

    @Override
    public void evictExpiredActive(Long eventId, long nowEpochMs) {
        redisTemplate.opsForZSet().removeRangeByScore(activeKey(eventId), 0, nowEpochMs);
    }
}

