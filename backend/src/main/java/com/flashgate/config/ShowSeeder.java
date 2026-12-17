package com.flashgate.config;

import com.flashgate.application.port.out.EventRepositoryPort;
import com.flashgate.application.port.out.VenueSeatRepositoryPort;
import com.flashgate.domain.event.Event;
import com.flashgate.domain.event.EventStatus;
import com.flashgate.domain.event.VenueSeat;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.time.OffsetDateTime;
import java.util.ArrayList;
import java.util.List;

/**
 * Idempotent startup seeder for release-day cinema shows and 150-seat venue layouts.
 */
@Component
public class ShowSeeder implements ApplicationRunner {

    private final EventRepositoryPort eventRepository;
    private final VenueSeatRepositoryPort venueSeatRepository;

    public ShowSeeder(
            EventRepositoryPort eventRepository,
            VenueSeatRepositoryPort venueSeatRepository
    ) {
        this.eventRepository = eventRepository;
        this.venueSeatRepository = venueSeatRepository;
    }

    @Override
    @Transactional
    public void run(ApplicationArguments args) {
        List<SeedShow> shows = List.of(
                new SeedShow(
                        "Deccan Storm — Telugu (IMAX 2D)",
                        "AMB Cinemas: Gachibowli — Screen 1",
                        OffsetDateTime.parse("2026-12-17T18:30:00+05:30").toInstant(),
                        "DECCAN_STORM_2026-12-17_1830",
                        500,
                        EventStatus.ON_SALE
                ),
                new SeedShow(
                        "Deccan Storm — Hindi (4DX)",
                        "PVR ICON: Lower Parel — Audi 3",
                        OffsetDateTime.parse("2026-12-17T21:45:00+05:30").toInstant(),
                        "DECCAN_STORM_2026-12-17_2145",
                        400,
                        EventStatus.ON_SALE
                ),
                new SeedShow(
                        "Madras Drift — Tamil (Dolby Atmos)",
                        "SPI Sathyam Cinemas: Royapettah — Main",
                        OffsetDateTime.parse("2026-12-18T19:00:00+05:30").toInstant(),
                        "MADRAS_DRIFT_2026-12-18_1900",
                        450,
                        EventStatus.ON_SALE
                ),
                new SeedShow(
                        "Monsoon Tales — Malayalam (2D)",
                        "INOX: Lido Mall — Screen 2",
                        OffsetDateTime.parse("2026-12-16T17:15:00+05:30").toInstant(),
                        "MONSOON_TALES_2026-12-16_1715",
                        200,
                        EventStatus.CLOSED
                )
        );

        for (SeedShow show : shows) {
            if (eventRepository.existsByScheduleKey(show.scheduleKey())) {
                continue;
            }
            Event saved = eventRepository.save(new Event(
                    null,
                    show.title(),
                    show.venueName(),
                    show.startsAt(),
                    show.scheduleKey(),
                    show.maxActiveShoppers(),
                    show.status(),
                    Instant.now()
            ));
            if (saved.status() == EventStatus.ON_SALE) {
                venueSeatRepository.saveAll(buildSeats(saved.id()));
            }
        }
    }

    private List<VenueSeat> buildSeats(Long eventId) {
        List<VenueSeat> seats = new ArrayList<>(150);
        for (char row = 'A'; row <= 'J'; row++) {
            String rowLabel = String.valueOf(row);
            String tier = row <= 'B' ? "NORMAL" : (row <= 'H' ? "GOLD" : "RECLINER");
            long pricePaise = row <= 'B' ? 15000L : (row <= 'H' ? 25000L : 45000L);
            for (int num = 1; num <= 15; num++) {
                seats.add(new VenueSeat(
                        null,
                        eventId,
                        rowLabel + num,
                        rowLabel,
                        num,
                        tier,
                        pricePaise
                ));
            }
        }
        return seats;
    }

    private record SeedShow(
            String title,
            String venueName,
            Instant startsAt,
            String scheduleKey,
            int maxActiveShoppers,
            EventStatus status
    ) {}
}

