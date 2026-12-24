package com.flashgate.application.service;

import com.flashgate.application.port.in.WaitingRoomUseCase;
import com.flashgate.application.port.out.PendingHoldPort;
import com.flashgate.application.port.out.WaitingRoomPort;
import com.flashgate.domain.queue.QueueStatus;
import com.flashgate.domain.queue.QueueStatus.State;

import java.util.List;
import java.util.Optional;

/**
 * Application service implementing two-room Redis ZSET waiting room and admission mechanics.
 */
public class WaitingRoomService implements WaitingRoomUseCase {

    private final WaitingRoomPort waitingRoomPort;
    private final PendingHoldPort pendingHoldPort;
    private final long activeTtlMs;
    private final int admissionBatchSize;

    public WaitingRoomService(
            WaitingRoomPort waitingRoomPort,
            PendingHoldPort pendingHoldPort,
            long activeTtlMs,
            int admissionBatchSize
    ) {
        this.waitingRoomPort = waitingRoomPort;
        this.pendingHoldPort = pendingHoldPort;
        this.activeTtlMs = activeTtlMs;
        this.admissionBatchSize = admissionBatchSize;
    }

    @Override
    public QueueStatus checkOrJoinQueue(Long eventId, Long userId) {
        Optional<String> activeHoldId = pendingHoldPort.findActiveHoldId(eventId, userId);
        if (activeHoldId.isPresent()) {
            return new QueueStatus(State.PENDING_CHECKOUT, null, null, activeHoldId.get());
        }

        long now = System.currentTimeMillis();

        Optional<Long> activeExpiry = waitingRoomPort.getActiveExpiry(eventId, userId);
        if (activeExpiry.isPresent() && activeExpiry.get() > now) {
            return new QueueStatus(State.ADMITTED, null, activeExpiry.get());
        }

        Optional<Long> rank = waitingRoomPort.getQueueRank(eventId, userId);
        if (rank.isEmpty()) {
            waitingRoomPort.enqueueIfAbsent(eventId, userId, now);
            rank = waitingRoomPort.getQueueRank(eventId, userId);
        }

        long position = rank.map(r -> r + 1).orElse(1L);
        return new QueueStatus(State.WAITING, position, null);
    }

    @Override
    public void admitBatch(Long eventId, int maxActiveShoppers) {
        long now = System.currentTimeMillis();
        waitingRoomPort.evictExpiredActive(eventId, now);

        long active = waitingRoomPort.activeCount(eventId);
        long remainingCapacity = maxActiveShoppers - active;
        if (remainingCapacity <= 0) {
            return;
        }

        int batch = (int) Math.min(admissionBatchSize, remainingCapacity);
        List<Long> nextUsers = waitingRoomPort.popNextBatch(eventId, batch);
        long expiresAt = now + activeTtlMs;
        for (Long userId : nextUsers) {
            waitingRoomPort.admitUser(eventId, userId, expiresAt);
        }
    }
}

