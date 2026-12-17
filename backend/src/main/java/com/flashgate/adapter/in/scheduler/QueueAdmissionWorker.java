package com.flashgate.adapter.in.scheduler;

import com.flashgate.application.port.in.EventUseCase;
import com.flashgate.application.port.in.WaitingRoomUseCase;
import com.flashgate.domain.event.Event;
import org.redisson.api.RLock;
import org.redisson.api.RedissonClient;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import java.util.concurrent.TimeUnit;

/**
 * Scheduled admission worker guarded by a Redisson Distributed Lock ({@link RLock})
 * so exactly one stateless instance executes {@code ZPOPMIN} and promotes an
 * admission batch per tick.
 */
@Component
public class QueueAdmissionWorker {

    private static final String LOCK_KEY = "lock:queue:admit";

    private final RedissonClient redissonClient;
    private final EventUseCase eventUseCase;
    private final WaitingRoomUseCase waitingRoomUseCase;
    private final long lockWaitSeconds;
    private final long lockLeaseSeconds;

    public QueueAdmissionWorker(
            RedissonClient redissonClient,
            EventUseCase eventUseCase,
            WaitingRoomUseCase waitingRoomUseCase,
            @Value("${queue.lock-wait-seconds}") long lockWaitSeconds,
            @Value("${queue.lock-lease-seconds}") long lockLeaseSeconds
    ) {
        this.redissonClient = redissonClient;
        this.eventUseCase = eventUseCase;
        this.waitingRoomUseCase = waitingRoomUseCase;
        this.lockWaitSeconds = lockWaitSeconds;
        this.lockLeaseSeconds = lockLeaseSeconds;
    }

    @Scheduled(fixedDelayString = "${queue.admission-interval-ms}")
    public void runAdmission() {
        RLock lock = redissonClient.getLock(LOCK_KEY);
        boolean acquired = false;
        try {
            acquired = lock.tryLock(lockWaitSeconds, lockLeaseSeconds, TimeUnit.SECONDS);
            if (!acquired) {
                return;
            }
            for (Event event : eventUseCase.listUpcomingEvents()) {
                waitingRoomUseCase.admitBatch(event.id(), event.maxActiveShoppers());
            }
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        } finally {
            if (acquired && lock.isHeldByCurrentThread()) {
                lock.unlock();
            }
        }
    }
}
