package com.karrman.driver.events;

import com.karrman.driver.config.KafkaTopicsConfig;
import com.karrman.events.PaymentCapturedEvent;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Component;

@Component
public class PaymentEventConsumer {
    private static final Logger log = LoggerFactory.getLogger(PaymentEventConsumer.class);

    @KafkaListener(topics = KafkaTopicsConfig.PAYMENT_EVENTS, groupId = "driver-app")
    public void onPaymentCaptured(PaymentCapturedEvent e) {
        log.info("💸 Payment captured for bookingId={} amount={}{}",
                e.bookingId(), e.amountMinor(), e.currency());
        // Optionally notify driver UI / status projection
    }
}
