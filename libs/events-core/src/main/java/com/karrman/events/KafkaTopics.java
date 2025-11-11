package com.karrman.events;

/**
 * KafkaTopics
 * ------------
 * Centralized Kafka topic definitions for all microservices.
 */
public final class KafkaTopics {

    private KafkaTopics() {} // prevent instantiation

    // 🚗 Driver-side events
    public static final String DRIVER_TRIP_EVENTS = "driver-trip-events";

    // 👤 Rider-side events
    public static final String RIDER_BOOKING_EVENTS = "booking-created-events";
    public static final String RIDER_PAYMENT_EVENTS = "rider-payment-events";

    // 💰 Common payment topic (optional, for multi-producer setup)
    public static final String PAYMENT_EVENTS = "payment-events";


}
