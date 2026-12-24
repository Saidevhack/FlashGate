package com.flashgate.adapter.out.redis;

import com.flashgate.application.port.out.SeatLockPort;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.data.redis.core.script.DefaultRedisScript;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.List;

/**
 * Redis Lua ({@code EVALSHA}) adapter for atomic all-or-nothing multi-seat locking.
 */
@Component
public class RedisSeatLockAdapter implements SeatLockPort {

    private static final DefaultRedisScript<Long> LOCK_SCRIPT = new DefaultRedisScript<>(
            """
            local seatsKey = KEYS[1]
            local holdKey = KEYS[2]
            local holdValue = ARGV[1]
            local ttlMs = tonumber(ARGV[2])
            local holdPayload = ARGV[3]

            for i = 4, #ARGV do
                local current = redis.call('HGET', seatsKey, ARGV[i])
                if current ~= 'AVAILABLE' then
                    return 0
                end
            end

            for i = 4, #ARGV do
                redis.call('HSET', seatsKey, ARGV[i], holdValue)
            end

            redis.call('SET', holdKey, holdPayload, 'PX', ttlMs)
            return 1
            """,
            Long.class
    );

    private final StringRedisTemplate redisTemplate;

    public RedisSeatLockAdapter(StringRedisTemplate redisTemplate) {
        this.redisTemplate = redisTemplate;
    }

    @Override
    public boolean tryLockSeats(
            Long eventId,
            Long userId,
            String holdId,
            List<String> seatIds,
            long ttlMs,
            String holdPayloadJson
    ) {
        List<String> keys = List.of(
                RedisSeatStatusAdapter.seatsKey(eventId),
                "hold:" + holdId
        );

        List<String> args = new ArrayList<>(3 + seatIds.size());
        args.add("HELD:" + userId + ":" + holdId);
        args.add(String.valueOf(ttlMs));
        args.add(holdPayloadJson);
        args.addAll(seatIds);

        Long result = redisTemplate.execute(LOCK_SCRIPT, keys, args.toArray());
        return Long.valueOf(1L).equals(result);
    }
}

