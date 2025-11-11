package com.karrman.driver.events;

import com.karrman.driver.config.KafkaTopicsConfig;
import com.karrman.driver.domain.TripTransaction;
import com.karrman.driver.enums.TripStatus;
import com.karrman.driver.repository.TripTransactionRepository;
import com.karrman.events.BookingCreatedEvent;
import com.karrman.events.TripStartedEvent;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Component;

import java.time.OffsetDateTime;
import java.time.ZoneOffset;
import java.util.UUID;

/**
 * BookingEventConsumer
 * ---------------------
 * Listens for BookingCreatedEvent messages from the rider-app and initializes
 * a driver-side TripTransaction ledger entry for each new confirmed booking.
 * Emits a follow-up TripStartedEvent for downstream services.
 */
@Component
public class BookingEventConsumer {

    private static final Logger log = LoggerFactory.getLogger(BookingEventConsumer.class);
    private final TripTransactionRepository repo;
    private final TripEventPublisher publisher;

    public BookingEventConsumer(TripTransactionRepository repo, TripEventPublisher publisher) {
        this.repo = repo;
        this.publisher = publisher;
    }

    /**
     * Handles booking creation events from rider-app.
     * Topic: rider-booking-events
     */
    @KafkaListener(
            topics = KafkaTopicsConfig.RIDER_BOOKING_EVENTS,
            groupId = "driver-app",
            containerFactory = "kafkaListenerContainerFactory"
    )
    public void onBookingCreated(BookingCreatedEvent event) {
        log.info("📥 Received BookingCreatedEvent: bookingId={} riderId={} provider={}",
                event.bookingId(), event.riderId(), event.providerId());

        try {
            // Idempotent: skip if trip already exists
            if (repo.findByBookingId(event.bookingId()).isPresent()) {
                log.info("⚠️ Trip already exists for bookingId={}, skipping initialization", event.bookingId());
                return;
            }

            // Build a new trip transaction
            TripTransaction trip = new TripTransaction();
            trip.setId(UUID.randomUUID());
            trip.setBookingId(event.bookingId());
            trip.setRiderId(event.riderId());
            trip.setProviderId(event.providerId());
            trip.setStatus(TripStatus.PENDING);
            trip.setCurrency(event.currency());
            trip.setCreatedAt(OffsetDateTime.now(ZoneOffset.UTC));

            // Convert fare from major units to minor (e.g., rupees → paise)
            if (event.fare() != null) {
                long fareMinor = event.fare().multiply(new java.math.BigDecimal(100)).longValue();
                trip.setFareAmountMinor(fareMinor);
            }

            repo.save(trip);
            log.info("✅ Created TripTransaction for bookingId={} tripId={}", event.bookingId(), trip.getId());

            // Immediately publish TripStartedEvent (optional business logic)
            publisher.publishTripStarted(new TripStartedEvent(
                    trip.getId(),
                    trip.getBookingId(),
                    trip.getRiderId(),
                    trip.getProviderId(),
                    null, // startLat not yet known
                    null, // startLon not yet known
                    OffsetDateTime.now(ZoneOffset.UTC)
            ));

        } catch (Exception e) {
            log.error("💥 Failed to process BookingCreatedEvent for bookingId={}: {}", event.bookingId(), e.getMessage(), e);
        }
    }
}
