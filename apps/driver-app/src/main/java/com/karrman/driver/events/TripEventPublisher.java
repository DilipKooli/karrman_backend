package com.karrman.driver.events;

import com.karrman.driver.config.KafkaTopicsConfig;
import com.karrman.events.*;
import org.apache.kafka.clients.producer.RecordMetadata;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.kafka.support.SendResult;
import org.springframework.stereotype.Service;

import java.util.concurrent.CompletableFuture;

/**
 * TripEventPublisher
 * -------------------
 * Publishes driver trip lifecycle events (started, ended, cancelled)
 * to the central "driver-trip-events" Kafka topic for the Rider App
 * and Analytics pipeline to consume.
 */
@Service
public class TripEventPublisher {

    private static final Logger log = LoggerFactory.getLogger(TripEventPublisher.class);

    private final KafkaTemplate<String, Object> kafka;

    public TripEventPublisher(KafkaTemplate<String, Object> kafka) {
        this.kafka = kafka;
    }

    // -------------------------------------------------------------------------
    // 🔄 Core generic publish method
    // -------------------------------------------------------------------------
    private <T extends TripEvent> void sendEvent(String topic, T event) {
        String key = event.bookingId().toString();
        CompletableFuture<SendResult<String, Object>> future =
                kafka.send(topic, key, event);

        future.whenComplete((result, ex) -> {
            if (ex != null) {
                log.error("💥 Failed to send {} for bookingId={} → {}",
                        event.getClass().getSimpleName(), event.bookingId(), ex.getMessage(), ex);
            } else {
                RecordMetadata m = result.getRecordMetadata();
                log.info("📤 Sent {} for bookingId={} → partition={} offset={}",
                        event.getClass().getSimpleName(), event.bookingId(), m.partition(), m.offset());
            }
        });
    }

    // -------------------------------------------------------------------------
    // 🚀 Trip Started
    // -------------------------------------------------------------------------
    public void publishTripStarted(TripStartedEvent event) {
        sendEvent(KafkaTopicsConfig.DRIVER_TRIP_EVENTS, event);
    }

    // -------------------------------------------------------------------------
    // 🏁 Trip Ended
    // -------------------------------------------------------------------------
    public void publishTripEnded(TripEndedEvent event) {
        sendEvent(KafkaTopicsConfig.DRIVER_TRIP_EVENTS, event);
    }

    // -------------------------------------------------------------------------
    // ❌ Trip Cancelled
    // -------------------------------------------------------------------------
    public void publishTripCancelled(TripCancelledEvent event) {
        sendEvent(KafkaTopicsConfig.DRIVER_TRIP_EVENTS, event);
    }

    /** 🆕 Publish TripCreatedEvent */
    public void publishTripCreated(TripCreatedEvent event) {
        try {
            kafka.send(KafkaTopicsConfig.DRIVER_TRIP_EVENTS, event.bookingId().toString(), event);
            log.info("📤 Sent TripCreatedEvent for tripId={} bookingId={}", event.tripId(), event.bookingId());
        } catch (Exception e) {
            log.error("⚠️ Failed to publish TripCreatedEvent for bookingId={}: {}", event.bookingId(), e.getMessage());
        }
    }
}
