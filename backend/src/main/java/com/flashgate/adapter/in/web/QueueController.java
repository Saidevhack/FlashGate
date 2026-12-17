package com.flashgate.adapter.in.web;

import com.flashgate.application.port.in.WaitingRoomUseCase;
import com.flashgate.domain.queue.QueueStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * Inbound REST adapter for virtual waiting room status polling and reconnect recovery.
 */
@RestController
@RequestMapping("/api/v1/events/{eventId}/queue")
public class QueueController {

    private final WaitingRoomUseCase waitingRoomUseCase;

    public QueueController(WaitingRoomUseCase waitingRoomUseCase) {
        this.waitingRoomUseCase = waitingRoomUseCase;
    }

    @GetMapping("/status")
    public ResponseEntity<QueueStatus> getQueueStatus(
            @PathVariable Long eventId,
            @AuthenticationPrincipal String userId
    ) {
        QueueStatus status = waitingRoomUseCase.checkOrJoinQueue(eventId, Long.parseLong(userId));
        return ResponseEntity.ok(status);
    }
}

