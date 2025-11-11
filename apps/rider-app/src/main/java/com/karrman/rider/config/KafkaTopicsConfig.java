package com.karrman.rider.config;

import org.apache.kafka.clients.admin.NewTopic;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.kafka.config.TopicBuilder;

/**
 * KafkaTopicsConfig
 * -----------------
 * Defines topic constants and ensures topic creation for Rider events.
 */
@Configuration
public class KafkaTopicsConfig {

    public static final String RIDER_BOOKING_EVENTS = "rider-booking-events";

    @Bean
    public NewTopic riderBookingEventsTopic() {
        return TopicBuilder.name(RIDER_BOOKING_EVENTS)
                .partitions(3)
                .replicas(1)
                .compact() // optional: compact topic for deduplication
                .build();
    }

//    public static final String RIDER_PAYMENT_EVENTS = "rider-payment-events";
//
//    @Bean
//    public NewTopic riderPaymentEventsTopic() {
//        return TopicBuilder.name(RIDER_PAYMENT_EVENTS)
//                .partitions(3).replicas(1).build();
//    }


    public static final String PAYMENT_EVENTS  = "payment-events";

    @Bean
    public NewTopic paymentEventsTopic() {
        return TopicBuilder.name(PAYMENT_EVENTS).partitions(3).replicas(1).build();
    }
}
