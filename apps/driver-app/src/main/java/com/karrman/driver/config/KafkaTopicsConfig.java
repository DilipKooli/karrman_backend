package com.karrman.driver.config;

import org.apache.kafka.clients.admin.NewTopic;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.kafka.config.TopicBuilder;

import static com.karrman.events.KafkaTopics.PAYMENT_EVENTS;

/**
 * KafkaTopicsConfig
 * -----------------
 * Defines Kafka topic names and ensures they exist at startup.
 */
@Configuration
public class KafkaTopicsConfig {

    public static final String DRIVER_TRIP_EVENTS = "driver-trip-events";
    public static final String RIDER_BOOKING_EVENTS = "rider-booking-events";
    public static final String PAYMENT_EVENTS = "payment-events";

    // ✅ Explicit public no-args constructor for Spring proxying
    public KafkaTopicsConfig() {}

    @Bean
    public NewTopic driverTripEventsTopic() {
        return TopicBuilder.name(DRIVER_TRIP_EVENTS)
                .partitions(3)
                .replicas(1)
                .build();
    }

    @Bean
    public NewTopic riderBookingEventsTopic() {
        return TopicBuilder.name(RIDER_BOOKING_EVENTS)
                .partitions(3)
                .replicas(1)
                .build();
    }

    @Bean
    public NewTopic paymentEventsTopic() {
        return TopicBuilder.name(PAYMENT_EVENTS)
                .partitions(3)
                .replicas(1)
                .build();
    }
}
