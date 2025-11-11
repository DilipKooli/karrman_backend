package com.karrman.rider.service;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.stereotype.Service;

import java.time.Duration;

/**
 * CacheService
 * ------------
 * General-purpose Redis cache helper for storing simple key-value pairs.
 * Used mainly for testing and for generic low-level caching across modules.
 *
 * Author: Raghunandan Mali
 */
@Service
public class CacheService {

    private static final Logger log = LoggerFactory.getLogger(CacheService.class);
    private final RedisTemplate<String, String> redis;

    public CacheService(RedisTemplate<String, String> redis) {
        this.redis = redis;
    }

    /** Store a key-value pair with a given TTL in seconds. */
    public void set(String key, String value, long ttlSeconds) {
        try {
            redis.opsForValue().set(key, value, Duration.ofSeconds(Math.max(ttlSeconds, 60)));
            log.debug("✅ Redis SET key={} ttl={}s", key, ttlSeconds);
        } catch (Exception e) {
            log.error("🚫 Redis SET failed for key={} – {}", key, e.getMessage());
        }
    }

    /** Retrieve a value by key. */
    public String get(String key) {
        try {
            String value = redis.opsForValue().get(key);
            log.debug("📥 Redis GET key={} -> {}", key, value);
            return value;
        } catch (Exception e) {
            log.error("🚫 Redis GET failed for key={} – {}", key, e.getMessage());
            return null;
        }
    }

    /** Delete a cached key. */
    public void delete(String key) {
        try {
            redis.delete(key);
            log.debug("🗑️ Redis DEL key={}", key);
        } catch (Exception e) {
            log.warn("⚠️ Redis DEL failed for key={} – {}", key, e.getMessage());
        }
    }

    /** Check if a key exists. */
    public boolean exists(String key) {
        try {
            Boolean exists = redis.hasKey(key);
            return exists != null && exists;
        } catch (Exception e) {
            log.warn("⚠️ Redis EXISTS failed for key={} – {}", key, e.getMessage());
            return false;
        }
    }
}
