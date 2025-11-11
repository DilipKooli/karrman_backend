package com.karrman.rider.service;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.web.client.RestTemplateBuilder;
import org.springframework.http.*;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestClientException;
import org.springframework.web.client.RestTemplate;
import java.time.Duration;
import java.util.UUID;
@Service
public class DriverServiceClient {
    private static final Logger log = LoggerFactory.getLogger(DriverServiceClient.class);
    private final RestTemplate restTemplate;
    private final String driverBaseUrl;

    public DriverServiceClient(
            RestTemplateBuilder builder,
            @Value("${driver.base-url:http://localhost:8081}") String driverBaseUrl
    ) {
        this.driverBaseUrl = driverBaseUrl;
        this.restTemplate = builder
                .setConnectTimeout(Duration.ofSeconds(2))
                .setReadTimeout(Duration.ofSeconds(3))
                .build();
    }

    public record InitRidePayload(
            UUID bookingId,
            UUID riderId,
            UUID driverId,
            UUID vehicleId,
            String routeCode,
            String providerId
    ) {}

    public void initRide(InitRidePayload payload) {
        String url = driverBaseUrl + "/driver/ride/init";
        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_JSON);

        try {
            restTemplate.postForEntity(url, new HttpEntity<>(payload, headers), Void.class);
            log.info("✅ Driver-App acknowledged ride init for bookingId={}", payload.bookingId());
        } catch (Exception e) {
            log.warn("⚠️ Driver-App init failed for bookingId={} - {}", payload.bookingId(), e.getMessage());
        }
    }
}
