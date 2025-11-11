package com.karrman.rider.events;
import com.karrman.events.TripEndedEvent;
import com.karrman.rider.enums.BookingStatus;
import com.karrman.rider.repository.BookingRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;

@Component
public class TripEndedEventConsumer {
    private static final Logger log = LoggerFactory.getLogger(TripEndedEventConsumer.class);
    private final BookingRepository bookingRepository;
    public TripEndedEventConsumer(BookingRepository bookingRepository) {
        this.bookingRepository = bookingRepository;
    }

    @KafkaListener(
            topics = "driver-trip-events",
            groupId = "rider-app",
            containerFactory = "tripEventListenerContainerFactory"
    )
    public void onTripEnded(TripEndedEvent event) {
        log.info("📥 Received TripEndedEvent for bookingId={} tripId={}", event.bookingId(), event.tripId());
        bookingRepository.findById(event.bookingId()).ifPresent(booking -> {
            booking.setStatus(BookingStatus.COMPLETED.name());
            booking.setFare(BigDecimal.valueOf(event.fareAmountMinor()));
            booking.setDistance(Double.valueOf(event.distanceMeters()));
            bookingRepository.save(booking);
            log.info("✅ Booking {} marked COMPLETED with fare={} {}", booking.getId(), event.fareAmountMinor(), event.currency());
        });
    }
}
