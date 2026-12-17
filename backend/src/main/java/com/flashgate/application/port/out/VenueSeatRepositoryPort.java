package com.flashgate.application.port.out;

import com.flashgate.domain.event.VenueSeat;

import java.util.List;

/**
 * Outbound port for persisting and querying {@link VenueSeat} domain records.
 */
public interface VenueSeatRepositoryPort {
    List<VenueSeat> findByEventId(Long eventId);
    List<VenueSeat> saveAll(List<VenueSeat> seats);
}

