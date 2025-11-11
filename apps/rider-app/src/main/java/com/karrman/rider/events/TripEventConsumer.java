package com.karrman.rider.events;

import com.karrman.events.TripStartedEvent;
import com.karrman.events.TripEndedEvent;
import com.karrman.events.TripCancelledEvent;
import com.karrman.rider.enums.BookingStatus;
import com.karrman.rider.repository.BookingRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;

@Component
public class TripEventConsumer {

    private static final Logger log = LoggerFactory.getLogger(TripEventConsumer.class);
    private final BookingRepository bookingRepository;

    public TripEventConsumer(BookingRepository bookingRepository) {
        this.bookingRepository = bookingRepository;
    }

    @KafkaListener(
            topics = "driver-trip-events",
            groupId = "rider-app",
            containerFactory = "tripEventListenerContainerFactory"
    )
    public void handleTripStarted(TripStartedEvent event) {
        log.info("📥 TripStartedEvent received: bookingId={} tripId={}", event.bookingId(), event.tripId());
        bookingRepository.findById(event.bookingId()).ifPresent(booking -> {
            booking.setStatus(BookingStatus.IN_PROGRESS.name());
            bookingRepository.save(booking);
            log.info("✅ Booking {} marked IN_PROGRESS", booking.getId());
        });
    }

    @KafkaListener(
            topics = "driver-trip-events",
            groupId = "rider-app",
            containerFactory = "tripEventListenerContainerFactory"
    )
    public void handleTripEnded(TripEndedEvent event) {
        log.info("📥 TripEndedEvent received: bookingId={} tripId={}", event.bookingId(), event.tripId());
        bookingRepository.findById(event.bookingId()).ifPresent(booking -> {
            booking.setStatus(BookingStatus.COMPLETED.name());
            booking.setFare(BigDecimal.valueOf(event.fareAmountMinor()));
            booking.setDistance(Double.valueOf(event.distanceMeters()));
            bookingRepository.save(booking);
            log.info("✅ Booking {} marked COMPLETED", booking.getId());
        });
    }

    @KafkaListener(
            topics = "driver-trip-events",
            groupId = "rider-app",
            containerFactory = "tripEventListenerContainerFactory"
    )
    public void handleTripCancelled(TripCancelledEvent event) {
        log.info("📥 TripCancelledEvent received: bookingId={} tripId={}", event.bookingId(), event.tripId());
        bookingRepository.findById(event.bookingId()).ifPresent(booking -> {
            booking.setStatus(BookingStatus.CANCELLED.name());
            bookingRepository.save(booking);
            log.info("🚫 Booking {} marked CANCELLED (reason: {})", booking.getId(), event.reason());
        });
    }
}
