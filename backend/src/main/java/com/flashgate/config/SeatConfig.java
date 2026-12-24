package com.flashgate.config;

import com.flashgate.application.port.in.SeatLockUseCase;
import com.flashgate.application.port.in.SeatStatusUseCase;
import com.flashgate.application.port.out.SeatLockPort;
import com.flashgate.application.port.out.SeatStatusPort;
import com.flashgate.application.port.out.VenueSeatRepositoryPort;
import com.flashgate.application.port.out.WaitingRoomPort;
import com.flashgate.application.service.SeatLockService;
import com.flashgate.application.service.SeatStatusService;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/**
 * Wires seat-map application services to their outbound ports.
 */
@Configuration
public class SeatConfig {

    @Bean
    public SeatStatusUseCase seatStatusUseCase(
            WaitingRoomPort waitingRoomPort,
            SeatStatusPort seatStatusPort,
            VenueSeatRepositoryPort venueSeatRepository
    ) {
        return new SeatStatusService(waitingRoomPort, seatStatusPort, venueSeatRepository);
    }

    @Bean
    public SeatLockUseCase seatLockUseCase(
            WaitingRoomPort waitingRoomPort,
            SeatLockPort seatLockPort
    ) {
        return new SeatLockService(waitingRoomPort, seatLockPort);
    }
}

