package com.karrman.rider.payments.events;

import com.karrman.rider.config.KafkaTopicsConfig;
import com.karrman.events.*;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Service;

@Service
public class PaymentEventPublisher {
    private static final Logger log = LoggerFactory.getLogger(PaymentEventPublisher.class);
    private final KafkaTemplate<String, Object> kafka;

    public PaymentEventPublisher(KafkaTemplate<String, Object> kafka) {
        this.kafka = kafka;
    }

    private void send(Object event, String key) {
        kafka.send(KafkaTopicsConfig.PAYMENT_EVENTS, key, event)
                .whenComplete((m, ex) -> {
                    if (ex != null) log.error("❌ Kafka publish failed: {}", ex.getMessage());
                });
    }

    public void publishInitiated(PaymentInitiatedEvent e) { send(e, e.bookingId().toString()); }
    public void publishConfirmed(PaymentConfirmedEvent e) { send(e, e.bookingId().toString()); }
    public void publishCaptured(PaymentCapturedEvent e)   { send(e, e.bookingId().toString()); }
    public void publishFailed(PaymentFailedEvent e)       { send(e, e.bookingId().toString()); }
    public void publishRefunded(PaymentRefundedEvent e)   { send(e, e.bookingId().toString()); }
}
