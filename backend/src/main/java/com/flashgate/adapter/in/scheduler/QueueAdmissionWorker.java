package com.flashgate.adapter.in.scheduler;

import com.flashgate.application.port.in.EventUseCase;
import com.flashgate.application.port.in.WaitingRoomUseCase;
import com.flashgate.domain.event.Event;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import java.time.Duration;

/**
 * Scheduled admission worker guarded by a Redis distributed lock so only one
 * stateless instance promotes waiting-room batches per tick.
 */
@Component
public class QueueAdmissionWorker {

    private static final String LOCK_KEY = "lock:queue:admit";

    private final StringRedisTemplate redisTemplate;
    private final EventUseCase eventUseCase;
    private final WaitingRoomUseCase waitingRoomUseCase;

    public QueueAdmissionWorker(
            StringRedisTemplate redisTemplate,
            EventUseCase eventUseCase,
            WaitingRoomUseCase waitingRoomUseCase
    ) {
        this.redisTemplate = redisTemplate;
        this.eventUseCase = eventUseCase;
        this.waitingRoomUseCase = waitingRoomUseCase;
    }

    @Scheduled(fixedDelayString = "${queue.admission-interval-ms}")
    public void runAdmission() {
        Boolean acquired = redisTemplate.opsForValue()
                .setIfAbsent(LOCK_KEY, "1", Duration.ofSeconds(4));
        if (!Boolean.TRUE.equals(acquired)) {
            return;
        }

        for (Event event : eventUseCase.listUpcomingEvents()) {
            waitingRoomUseCase.admitBatch(event.id(), event.maxActiveShoppers());
        }
    }
}

