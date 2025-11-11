package com.karrman.rider.service;

import com.karrman.rider.config.RedisConfigProperties;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.stereotype.Service;

import java.time.Duration;

/**
 * SearchCacheService
 * -------------------
 * A small abstraction layer around Redis for caching short-lived search
 * or tracking state — e.g., allRoutesLoaded:<searchReqId>, RideTracking:<rideId>.
 */
//@Service
//public class SearchCacheService {
//
//    private final RedisTemplate<String, String> redis;
//    private final RedisConfigProperties props;
//
//    public SearchCacheService(RedisTemplate<String, String> redis,
//                              RedisConfigProperties props) {
//        this.redis = redis;
//        this.props = props;
//    }
//
//    /** Mark that all routes for a search request have been loaded. */
//    public void markAllRoutesLoaded(String searchReqId) {
//        String key = "allRoutesLoaded:" + searchReqId;
//        redis.opsForValue().set(
//                key,
//                "1",
//                Duration.ofSeconds(props.getTtlSearchRoutesLoaded())
//        );
//    }
//
//    /** Check if all routes for a search request have been loaded. */
//    public boolean isAllRoutesLoaded(String searchReqId) {
//        String key = "allRoutesLoaded:" + searchReqId;
//        Boolean exists = redis.hasKey(key);
//        return exists != null && exists;
//    }
//
//    /** Store tracking key for a Beckn BPP ride tracking event. */
//    public void setRideTrackingKey(String rideId, String msgId) {
//        String key = "RideTracking:" + rideId;
//        redis.opsForValue().set(
//                key,
//                msgId,
//                Duration.ofSeconds(props.getTtlTrackKey())
//        );
//    }
//
//    /** Retrieve the tracking message ID for a given ride. */
//    public String getRideTrackingKey(String rideId) {
//        String key = "RideTracking:" + rideId;
//        return redis.opsForValue().get(key);
//    }
//
//    /** Optional cleanup method (not strictly required). */
//    public void clearSearch(String searchReqId) {
//        redis.delete("allRoutesLoaded:" + searchReqId);
//    }
//}




import org.slf4j.Logger;
import org.slf4j.LoggerFactory;


/**
 * SearchCacheService (Production Ready)
 * -------------------------------------
 * Caches transient rider-side state in Redis:
 *   - Search route completion flags
 *   - Ride tracking message IDs (Beckn)
 *
 * Namespaces:
 *   cache:search:routes:{searchReqId}
 *   cache:track:ride:{rideId}
 *
 * TTLs:
 *   Controlled via RedisConfigProperties (searchRoutesLoaded, trackKey)
 *
 * Author: Raghunandan Mali
 */
@Service
public class SearchCacheService {

    private static final Logger log = LoggerFactory.getLogger(SearchCacheService.class);

    private final RedisTemplate<String, String> redis;
    private final RedisConfigProperties props;

    public SearchCacheService(RedisTemplate<String, String> redis, RedisConfigProperties props) {
        this.redis = redis;
        this.props = props;
    }

    // ---------------------------------------------------------------
    // 🔹 SEARCH ROUTE STATE
    // ---------------------------------------------------------------

    /** Mark that all routes for a search request have been loaded. */
    public void markAllRoutesLoaded(String searchReqId) {
        String key = keySearch(searchReqId);
        try {
            redis.opsForValue().set(key, "1", safeTtl(props.getTtlSearchRoutesLoaded()));
            log.debug("✅ Redis: marked routes loaded for {}", searchReqId);
        } catch (Exception e) {
            log.error("🚫 Redis write failed for searchReqId={}: {}", searchReqId, e.getMessage());
        }
    }

    /** Check if all routes for a search request have been loaded. */
    public boolean isAllRoutesLoaded(String searchReqId) {
        try {
            String key = keySearch(searchReqId);
            Boolean exists = redis.hasKey(key);
            return exists != null && exists;
        } catch (Exception e) {
            log.warn("⚠️ Redis check failed for searchReqId={}: {}", searchReqId, e.getMessage());
            return false;
        }
    }

    /** Clear search route key manually. */
    public void clearSearch(String searchReqId) {
        try {
            redis.delete(keySearch(searchReqId));
            log.debug("🧹 Redis: cleared search cache for {}", searchReqId);
        } catch (Exception e) {
            log.warn("⚠️ Redis delete failed for searchReqId={}: {}", searchReqId, e.getMessage());
        }
    }

    // ---------------------------------------------------------------
    // 🔹 RIDE TRACKING KEYS (Beckn Tracking)
    // ---------------------------------------------------------------

    /** Store tracking message ID for a Beckn ride tracking event. */
    public void setRideTrackingKey(String rideId, String msgId) {
        String key = keyTrack(rideId);
        try {
            redis.opsForValue().set(key, msgId, safeTtl(props.getTtlTrackKey()));
            log.debug("🚗 Redis: set ride tracking key for rideId={} msgId={}", rideId, msgId);
        } catch (Exception e) {
            log.error("🚫 Redis setRideTrackingKey failed for rideId={}: {}", rideId, e.getMessage());
        }
    }

    /** Retrieve the tracking message ID for a given ride. */
    public String getRideTrackingKey(String rideId) {
        try {
            String key = keyTrack(rideId);
            String msgId = redis.opsForValue().get(key);
            log.debug("📡 Redis: fetched tracking key for rideId={} -> {}", rideId, msgId);
            return msgId;
        } catch (Exception e) {
            log.error("🚫 Redis getRideTrackingKey failed for rideId={}: {}", rideId, e.getMessage());
            return null;
        }
    }

    // ---------------------------------------------------------------
    // 🔹 Utility helpers
    // ---------------------------------------------------------------

    private Duration safeTtl(long seconds) {
        return Duration.ofSeconds(Math.max(seconds, 60)); // at least 1 minute
    }

    private static String keySearch(String id) {
        return "cache:search:routes:" + id;
    }

    private static String keyTrack(String id) {
        return "cache:track:ride:" + id;
    }
}
