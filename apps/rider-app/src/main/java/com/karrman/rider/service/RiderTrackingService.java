package com.karrman.rider.service;

import com.karrman.rider.api.dto.LiveLocationView;
import org.slf4j.*;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import java.time.OffsetDateTime;
import java.util.UUID;

@Service
public class RiderTrackingService {
    private static final Logger log = LoggerFactory.getLogger(RiderTrackingService.class);
    private static final String LIVE_KEY_FMT = "trip:location:%s";

    private final StringRedisTemplate redis;

    public RiderTrackingService(StringRedisTemplate redis) {
        this.redis = redis;
    }

    public LiveLocationView getLiveLocation(UUID tripId) {
        final String key = LIVE_KEY_FMT.formatted(tripId);
        String json = redis.opsForValue().get(key);
        if (json == null) {
            log.info("No active live location in Redis for tripId={}", tripId);
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "No active live location");
        }
        // Expecting {"lat":..,"lon":..,"speed":..,"heading":..,"ts":"..."}
        try {
            Parsed p = parse(json);
            return new LiveLocationView(
                    tripId, p.lat, p.lon, p.speed, p.heading, p.ts
            );
        } catch (Exception ex) {
            log.warn("Failed to parse Redis live location for tripId={} payload={}", tripId, json);
            throw new ResponseStatusException(HttpStatus.INTERNAL_SERVER_ERROR, "Corrupt live location");
        }
    }

    private record Parsed(double lat, double lon, double speed, double heading, OffsetDateTime ts) {}

    private Parsed parse(String json) {
        // Minimal JSON parsing without mapper (fast path). Safe because we control the writer.
        // You can swap with Jackson if you prefer.
        double lat = extractDouble(json, "\"lat\":", ',');
        double lon = extractDouble(json, "\"lon\":", ',');
        double speed = extractDouble(json, "\"speed\":", ',');
        double heading = extractDouble(json, "\"heading\":", ',');
        String tsStr = extractString(json, "\"ts\":\"", '"');
        OffsetDateTime ts = OffsetDateTime.parse(tsStr);
        return new Parsed(lat, lon, speed, heading, ts);
    }

    private double extractDouble(String src, String key, char until) {
        int i = src.indexOf(key);
        if (i < 0) throw new IllegalArgumentException("Missing " + key);
        i += key.length();
        int j = src.indexOf(until, i);
        if (j < 0) j = src.indexOf('}', i);
        return Double.parseDouble(src.substring(i, j));
    }

    private String extractString(String src, String key, char end) {
        int i = src.indexOf(key);
        if (i < 0) throw new IllegalArgumentException("Missing " + key);
        i += key.length();
        int j = src.indexOf(end, i);
        return src.substring(i, j);
    }
}
