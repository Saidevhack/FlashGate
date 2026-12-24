package com.flashgate.adapter.out.redis;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.flashgate.application.port.in.EventUseCase.EventLayoutResult;
import com.flashgate.application.port.out.LayoutCachePort;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Component;

import java.util.Optional;

/**
 * Redis cache adapter storing static venue layouts indefinitely under {@code layout:event:{eventId}}.
 */
@Component
public class RedisLayoutCacheAdapter implements LayoutCachePort {

    private final StringRedisTemplate redisTemplate;
    private final ObjectMapper objectMapper;

    public RedisLayoutCacheAdapter(StringRedisTemplate redisTemplate) {
        this.redisTemplate = redisTemplate;
        this.objectMapper = new ObjectMapper().findAndRegisterModules();
    }

    private static String key(Long eventId) {
        return "layout:event:" + eventId;
    }

    @Override
    public Optional<EventLayoutResult> getLayout(Long eventId) {
        String json = redisTemplate.opsForValue().get(key(eventId));
        if (json == null) {
            return Optional.empty();
        }
        try {
            return Optional.of(objectMapper.readValue(json, EventLayoutResult.class));
        } catch (JsonProcessingException e) {
            return Optional.empty();
        }
    }

    @Override
    public void putLayout(Long eventId, EventLayoutResult layout) {
        try {
            redisTemplate.opsForValue().set(key(eventId), objectMapper.writeValueAsString(layout));
        } catch (JsonProcessingException ignored) {
        }
    }
}

