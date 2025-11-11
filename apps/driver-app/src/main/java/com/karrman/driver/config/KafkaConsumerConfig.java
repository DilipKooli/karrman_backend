package com.karrman.driver.config;

import com.karrman.events.BookingCreatedEvent;
import com.karrman.events.PaymentCapturedEvent;
import org.apache.kafka.clients.consumer.ConsumerConfig;
import org.apache.kafka.common.serialization.StringDeserializer;
import org.springframework.context.annotation.*;
import org.springframework.kafka.annotation.EnableKafka;
import org.springframework.kafka.config.ConcurrentKafkaListenerContainerFactory;
import org.springframework.kafka.core.*;
import org.springframework.kafka.support.serializer.ErrorHandlingDeserializer;
import org.springframework.kafka.support.serializer.JsonDeserializer;

import java.util.HashMap;
import java.util.Map;

/**
 * KafkaConsumerConfig (Driver-App)
 * --------------------------------
 * Centralized consumer configuration for both BookingCreatedEvent and PaymentCapturedEvent.
 * Uses explicit deserializer bindings for production reliability.
 */
@EnableKafka
@Configuration
public class KafkaConsumerConfig {

    private static final String BOOTSTRAP = "localhost:9092";
    private static final String GROUP_ID = "driver-app";

    // --------------------------
    // BookingCreatedEvent Factory
    // --------------------------
    @Bean
    public ConsumerFactory<String, BookingCreatedEvent> bookingCreatedConsumerFactory() {
        JsonDeserializer<BookingCreatedEvent> deserializer =
                new JsonDeserializer<>(BookingCreatedEvent.class, false);
        deserializer.addTrustedPackages("com.karrman.events");
        deserializer.ignoreTypeHeaders();

        Map<String, Object> props = baseProps();
        return new DefaultKafkaConsumerFactory<>(props, new StringDeserializer(), deserializer);
    }

    @Bean
    public ConcurrentKafkaListenerContainerFactory<String, BookingCreatedEvent>
    bookingCreatedListenerContainerFactory() {
        var factory = new ConcurrentKafkaListenerContainerFactory<String, BookingCreatedEvent>();
        factory.setConsumerFactory(bookingCreatedConsumerFactory());
        factory.setConcurrency(3);
        factory.setMissingTopicsFatal(false);
        return factory;
    }

    // --------------------------
    // PaymentCapturedEvent Factory
    // --------------------------
    @Bean
    public ConsumerFactory<String, PaymentCapturedEvent> paymentCapturedConsumerFactory() {
        JsonDeserializer<PaymentCapturedEvent> deserializer =
                new JsonDeserializer<>(PaymentCapturedEvent.class, false);
        deserializer.addTrustedPackages("com.karrman.events");
        deserializer.ignoreTypeHeaders();

        Map<String, Object> props = baseProps();
        return new DefaultKafkaConsumerFactory<>(props, new StringDeserializer(), deserializer);
    }

    @Bean
    public ConcurrentKafkaListenerContainerFactory<String, PaymentCapturedEvent>
    paymentCapturedListenerContainerFactory() {
        var factory = new ConcurrentKafkaListenerContainerFactory<String, PaymentCapturedEvent>();
        factory.setConsumerFactory(paymentCapturedConsumerFactory());
        factory.setConcurrency(3);
        factory.setMissingTopicsFatal(false);
        return factory;
    }

    // --------------------------
    // Common configuration
    // --------------------------
    private Map<String, Object> baseProps() {
        Map<String, Object> props = new HashMap<>();
        props.put(ConsumerConfig.BOOTSTRAP_SERVERS_CONFIG, BOOTSTRAP);
        props.put(ConsumerConfig.GROUP_ID_CONFIG, GROUP_ID);
        props.put(ConsumerConfig.AUTO_OFFSET_RESET_CONFIG, "earliest");
        props.put(ConsumerConfig.KEY_DESERIALIZER_CLASS_CONFIG, StringDeserializer.class);
        props.put(ConsumerConfig.VALUE_DESERIALIZER_CLASS_CONFIG, ErrorHandlingDeserializer.class);
        props.put(JsonDeserializer.TRUSTED_PACKAGES, "com.karrman.events");
        return props;
    }
}
