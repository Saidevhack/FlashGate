package com.flashgate.config;

import com.flashgate.application.port.out.EventRepositoryPort;
import com.flashgate.application.port.out.VenueSeatRepositoryPort;
import com.flashgate.domain.event.Event;
import com.flashgate.domain.event.EventStatus;
import com.flashgate.domain.event.VenueSeat;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.time.LocalDate;
import java.time.LocalTime;
import java.time.ZoneId;
import java.util.ArrayList;
import java.util.List;

/**
 * Idempotent startup seeder for release-day cinema shows and 150-seat venue layouts.
 */
@Component
@ConditionalOnProperty(name = "app.seed.enabled", havingValue = "true", matchIfMissing = true)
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
        ZoneId ist = ZoneId.of("Asia/Kolkata");
        LocalDate today = LocalDate.now(ist);
        LocalDate tomorrow = today.plusDays(1);
        LocalDate dayAfter = today.plusDays(2);
        LocalDate yesterday = today.minusDays(1);
        List<SeedShow> shows = List.of(
                new SeedShow(
                        "Deccan Storm — Telugu (IMAX 2D)",
                        "AMB Cinemas: Gachibowli — Screen 1",
                        tomorrow.atTime(LocalTime.of(18, 30)).atZone(ist).toInstant(),
                        "DECCAN_STORM_" + tomorrow + "_1830",
                        500,
                        EventStatus.ON_SALE
                ),
                new SeedShow(
                        "Deccan Storm — Hindi (4DX)",
                        "PVR ICON: Lower Parel — Audi 3",
                        tomorrow.atTime(LocalTime.of(21, 45)).atZone(ist).toInstant(),
                        "DECCAN_STORM_" + tomorrow + "_2145",
                        400,
                        EventStatus.ON_SALE
                ),
                new SeedShow(
                        "Madras Drift — Tamil (Dolby Atmos)",
                        "SPI Sathyam Cinemas: Royapettah — Main",
                        dayAfter.atTime(LocalTime.of(19, 0)).atZone(ist).toInstant(),
                        "MADRAS_DRIFT_" + dayAfter + "_1900",
                        450,
                        EventStatus.ON_SALE
                ),
                new SeedShow(
                        "Monsoon Tales — Malayalam (2D)",
                        "INOX: Lido Mall — Screen 2",
                        yesterday.atTime(LocalTime.of(17, 15)).atZone(ist).toInstant(),
                        "MONSOON_TALES_" + yesterday + "_1715",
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

