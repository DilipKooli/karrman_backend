package com.karrman.rider.events;

import com.karrman.events.BookingCreatedEvent;
import com.karrman.rider.config.KafkaTopicsConfig;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Service;

@Service
public class BookingEventPublisher {

    private static final Logger log = LoggerFactory.getLogger(BookingEventPublisher.class);

    // Change from specific BookingCreatedEvent to generic Object
    private final KafkaTemplate<String, BookingCreatedEvent> kafka;

    // Update constructor parameter type
    public BookingEventPublisher(KafkaTemplate<String, BookingCreatedEvent> kafka) {
        this.kafka = kafka;
    }

    public void publishBookingCreated(BookingCreatedEvent event) {
        try {
            kafka.send(KafkaTopicsConfig.RIDER_BOOKING_EVENTS, event.bookingId().toString(), event);
            log.info("📤 BookingCreatedEvent published → topic={} bookingId={}",
                    KafkaTopicsConfig.RIDER_BOOKING_EVENTS, event.bookingId());
        } catch (Exception e) {
            log.error("🚫 Failed to publish BookingCreatedEvent bookingId={} : {}",
                    event.bookingId(), e.getMessage(), e);
        }
    }
}