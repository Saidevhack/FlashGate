package com.flashgate.config;

import com.flashgate.application.port.in.EventUseCase;
import com.flashgate.application.port.out.EventRepositoryPort;
import com.flashgate.application.port.out.LayoutCachePort;
import com.flashgate.application.port.out.VenueSeatRepositoryPort;
import com.flashgate.application.service.EventService;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/**
 * Wires event application services to their outbound ports.
 */
@Configuration
public class EventConfig {

    @Bean
    public EventUseCase eventUseCase(
            EventRepositoryPort eventRepository,
            VenueSeatRepositoryPort venueSeatRepository,
            LayoutCachePort layoutCachePort
    ) {
        return new EventService(eventRepository, venueSeatRepository, layoutCachePort);
    }
}
