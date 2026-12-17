package com.flashgate.application.port.out;

import com.flashgate.application.port.in.EventUseCase.EventLayoutResult;

import java.util.Optional;

/**
 * Outbound port for caching static event venue layouts.
 */
public interface LayoutCachePort {
    Optional<EventLayoutResult> getLayout(Long eventId);
    void putLayout(Long eventId, EventLayoutResult layout);
}

