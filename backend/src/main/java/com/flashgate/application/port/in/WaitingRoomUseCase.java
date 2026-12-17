package com.flashgate.application.port.in;

import com.flashgate.domain.queue.QueueStatus;

/**
 * Inbound port for virtual waiting room polling, reconnect recovery, and batch admission.
 */
public interface WaitingRoomUseCase {

    QueueStatus checkOrJoinQueue(Long eventId, Long userId);

    void admitBatch(Long eventId, int maxActiveShoppers);
}

