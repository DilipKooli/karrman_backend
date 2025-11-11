package com.karrman.events;

/**
 * KafkaTopicsConfig (shared)
 * --------------------------
 * Defines canonical Kafka topic names used across Rider and Driver apps.
 * All event producers and consumers should reference these constants.
 */
public final class KafkaTopicsConfig {

    private KafkaTopicsConfig() {} // prevent instantiation

    // Topic for trip lifecycle events
    public static final String DRIVER_TRIP_EVENTS = "driver-trip-events";

    // Topic for rider-side booking lifecycle events
    public static final String RIDER_BOOKING_EVENTS = "rider-booking-events";

    // Topic for all rider-side payment events
    public static final String RIDER_PAYMENT_EVENTS = "rider-payment-events";
}
