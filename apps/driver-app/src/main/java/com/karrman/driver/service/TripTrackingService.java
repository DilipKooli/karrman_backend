package com.karrman.driver.service;

import com.karrman.driver.api.dto.TripLocationUpdate;
import com.karrman.driver.config.TripTrackingProperties;
import org.slf4j.*;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Service;
import java.time.Duration;
import java.time.OffsetDateTime;
import java.time.ZoneOffset;
import java.util.Map;

@Service
public class TripTrackingService {
    private static final Logger log = LoggerFactory.getLogger(TripTrackingService.class);

    // Redis key pattern (stable contract)
    private static final String LIVE_KEY_FMT = "trip:location:%s";

    private final StringRedisTemplate redis;
    private final TripTrackingProperties props;

    public TripTrackingService(StringRedisTemplate redis, TripTrackingProperties props) {
        this.redis = redis;
        this.props = props;
    }

    public void updateDriverLocation(TripLocationUpdate req) {
        final String key = LIVE_KEY_FMT.formatted(req.tripId());
        // Store a compact JSON line; easy to parse, small, stable
        // Example: {"lat":12.34,"lon":56.78,"speed":40.0,"heading":180.0,"ts":"2025-11-05T06:55:00Z"}
        String payload = toJson(req);
        redis.opsForValue().set(key, payload, Duration.ofSeconds(props.getLiveTtlSeconds()));
        log.debug("Updated live location in Redis key={} ttl={}s", key, props.getLiveTtlSeconds());
    }

    private String toJson(TripLocationUpdate req) {
        double speed = req.speedKmph() == null ? 0.0 : req.speedKmph();
        double heading = req.headingDeg() == null ? 0.0 : req.headingDeg();
        String ts = OffsetDateTime.now(ZoneOffset.UTC).toString();
        // Manual JSON to avoid bringing an extra mapper here
        return "{\"lat\":" + req.lat() +
                ",\"lon\":" + req.lon() +
                ",\"speed\":" + speed +
                ",\"heading\":" + heading +
                ",\"ts\":\"" + ts + "\"}";
    }
}
