package com.flashgate.config;

import com.flashgate.application.port.in.WaitingRoomUseCase;
import com.flashgate.application.port.out.WaitingRoomPort;
import com.flashgate.application.service.WaitingRoomService;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/**
 * Wires the virtual waiting room application service with environment-configured batch and TTL settings.
 */
@Configuration
public class WaitingRoomConfig {

    @Bean
    public WaitingRoomUseCase waitingRoomUseCase(
            WaitingRoomPort waitingRoomPort,
            @Value("${queue.active-ttl-ms}") long activeTtlMs,
            @Value("${queue.admission-batch-size}") int admissionBatchSize
    ) {
        return new WaitingRoomService(waitingRoomPort, activeTtlMs, admissionBatchSize);
    }
}

