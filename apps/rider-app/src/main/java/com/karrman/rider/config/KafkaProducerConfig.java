package com.karrman.rider.config;

import com.karrman.events.BookingCreatedEvent;
import com.karrman.events.PaymentEvents;
import org.apache.kafka.clients.producer.ProducerConfig;
import org.apache.kafka.common.serialization.StringSerializer;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.kafka.core.DefaultKafkaProducerFactory;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.kafka.core.ProducerFactory;
import org.springframework.kafka.support.serializer.JsonSerializer;

import java.util.HashMap;
import java.util.Map;

/**
 * KafkaProducerConfig
 * -------------------
 * Provides a KafkaTemplate<String, Object> that can send structured JSON events
 * (like BookingCreatedEvent) to Kafka topics.
 */
//@Configuration
//public class KafkaProducerConfig {
//
//    @Value("${spring.kafka.bootstrap-servers:localhost:9092}")
//    private String bootstrapServers;
//
//    @Bean
//    public ProducerFactory<String, Object> producerFactory() {
//        Map<String, Object> props = new HashMap<>();
//        props.put(ProducerConfig.BOOTSTRAP_SERVERS_CONFIG, bootstrapServers);
//        props.put(ProducerConfig.KEY_SERIALIZER_CLASS_CONFIG, StringSerializer.class);
//        props.put(ProducerConfig.VALUE_SERIALIZER_CLASS_CONFIG, JsonSerializer.class);
//
//        // Disable type headers for cleaner interoperability with non-Spring consumers
//        props.put(JsonSerializer.ADD_TYPE_INFO_HEADERS, false);
//        // Ensure messages are retried safely if transient network errors occur
//        props.put(ProducerConfig.ACKS_CONFIG, "all");
//        props.put(ProducerConfig.RETRIES_CONFIG, 3);
//        props.put(ProducerConfig.LINGER_MS_CONFIG, 5);
//
//        return new DefaultKafkaProducerFactory<>(props);
//    }
//
//    @Bean
//    public KafkaTemplate<String, Object> kafkaTemplate() {
//        return new KafkaTemplate<>(producerFactory());
//    }
//}

@Configuration
public class KafkaProducerConfig {

    @Value("${spring.kafka.bootstrap-servers:localhost:9092}")
    private String bootstrapServers;

    // Your existing generic producer factory
    @Bean
    public ProducerFactory<String, Object> producerFactory() {
        Map<String, Object> props = new HashMap<>();
        props.put(ProducerConfig.BOOTSTRAP_SERVERS_CONFIG, bootstrapServers);
        props.put(ProducerConfig.KEY_SERIALIZER_CLASS_CONFIG, StringSerializer.class);
        props.put(ProducerConfig.VALUE_SERIALIZER_CLASS_CONFIG, JsonSerializer.class);
        props.put(JsonSerializer.ADD_TYPE_INFO_HEADERS, false);
        props.put(ProducerConfig.ACKS_CONFIG, "all");
        props.put(ProducerConfig.RETRIES_CONFIG, 3);
        props.put(ProducerConfig.LINGER_MS_CONFIG, 5);
        return new DefaultKafkaProducerFactory<>(props);
    }

    // Your existing generic template
    @Bean
    public KafkaTemplate<String, Object> kafkaTemplate() {
        return new KafkaTemplate<>(producerFactory());
    }

    // ADD THIS: Specific producer factory for BookingCreatedEvent
    @Bean
    public ProducerFactory<String, BookingCreatedEvent> bookingEventProducerFactory() {
        Map<String, Object> props = new HashMap<>();
        props.put(ProducerConfig.BOOTSTRAP_SERVERS_CONFIG, bootstrapServers);
        props.put(ProducerConfig.KEY_SERIALIZER_CLASS_CONFIG, StringSerializer.class);
        props.put(ProducerConfig.VALUE_SERIALIZER_CLASS_CONFIG, JsonSerializer.class);
        props.put(JsonSerializer.ADD_TYPE_INFO_HEADERS, false);
        props.put(ProducerConfig.ACKS_CONFIG, "all");
        props.put(ProducerConfig.RETRIES_CONFIG, 3);
        props.put(ProducerConfig.LINGER_MS_CONFIG, 5);
        return new DefaultKafkaProducerFactory<>(props);
    }

    private Map<String, Object> baseProducerProps() {
        Map<String, Object> props = new HashMap<>();
        props.put(ProducerConfig.BOOTSTRAP_SERVERS_CONFIG, bootstrapServers);
        props.put(ProducerConfig.KEY_SERIALIZER_CLASS_CONFIG, StringSerializer.class);
        props.put(ProducerConfig.VALUE_SERIALIZER_CLASS_CONFIG, JsonSerializer.class);
        props.put(JsonSerializer.ADD_TYPE_INFO_HEADERS, false);
        props.put(ProducerConfig.ACKS_CONFIG, "all");
        props.put(ProducerConfig.RETRIES_CONFIG, 3);
        props.put(ProducerConfig.LINGER_MS_CONFIG, 5);
        return props;
    }


    // ADD THIS: Specific template for BookingCreatedEvent
    @Bean
    public KafkaTemplate<String, BookingCreatedEvent> bookingEventKafkaTemplate() {
        return new KafkaTemplate<>(bookingEventProducerFactory());
    }

//    // ---- Payment events ----
//    @Bean
//    public ProducerFactory<String, PaymentEvents.PaymentInitiatedEvent> paymentInitiatedProducerFactory() {
//        return new DefaultKafkaProducerFactory<>(baseProps());
//    }
//
//    @Bean
//    public ProducerFactory<String, PaymentEvents.PaymentConfirmedEvent> paymentConfirmedProducerFactory() {
//        return new DefaultKafkaProducerFactory<>(baseProps());
//    }
//
//    @Bean
//    public KafkaTemplate<String, PaymentEvents.PaymentInitiatedEvent> paymentInitiatedKafkaTemplate() {
//        return new KafkaTemplate<>(paymentInitiatedProducerFactory());
//    }
//
//    @Bean
//    public KafkaTemplate<String, PaymentEvents.PaymentConfirmedEvent> paymentConfirmedKafkaTemplate() {
//        return new KafkaTemplate<>(paymentConfirmedProducerFactory());
//    }
}
