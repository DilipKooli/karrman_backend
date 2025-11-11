//package com.karrman.rider.controller;
//
//import com.karrman.rider.service.SearchCacheService;
//import org.springframework.web.bind.annotation.*;
//
//@RestController
//@RequestMapping("/test/cache")
//public class CacheTestController {
//
//    private final SearchCacheService cacheService;
//
//    public CacheTestController(SearchCacheService cacheService) {
//        this.cacheService = cacheService;
//    }
//
//    // http://localhost:8080/test/cache/set/abc123
//    @GetMapping("/set/{id}")
//    public String set(@PathVariable String id) {
//        cacheService.markAllRoutesLoaded(id);
//        return "✅ Key set: allRoutesLoaded:" + id;
//    }
//
//    // http://localhost:8080/test/cache/get/abc123
//    @GetMapping("/get/{id}")
//    public String get(@PathVariable String id) {
//        boolean loaded = cacheService.isAllRoutesLoaded(id);
//        return "🔍 allRoutesLoaded:" + id + " = " + loaded;
//    }
//}


package com.karrman.rider.api.controller;

import com.karrman.rider.service.CacheService;
import org.springframework.context.annotation.Profile;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;

/**
 * CacheTestController
 * --------------------
 * Diagnostic-only controller for verifying Redis connectivity and TTLs.
 * Not used in production endpoints.
 */
@RestController
@RequestMapping("/test/cache")
@Profile("dev")
@Tag(name = "Cache Test", description = "Local dev cache helpers (dev profile)")
public class CacheTestController {

    private final CacheService cacheService;

    public CacheTestController(CacheService cacheService) {
        this.cacheService = cacheService;
    }

    @GetMapping("/set/{id}")
    @Operation(summary = "Set key", description = "Sets a test cache key with TTL")
    public ResponseEntity<String> set(@PathVariable String id,
                                      @RequestParam(defaultValue = "test-value") String value,
                                      @RequestParam(defaultValue = "60") long ttl) {
        cacheService.set("test:" + id, value, ttl);
        return ResponseEntity.ok("✅ Set key test:" + id + " = " + value + " (TTL=" + ttl + "s)");
    }

    @GetMapping("/get/{id}")
    @Operation(summary = "Get key", description = "Gets a test cache key value")
    public ResponseEntity<String> get(@PathVariable String id) {
        String value = cacheService.get("test:" + id);
        return ResponseEntity.ok(value != null ? "📦 Value: " + value : "❌ Not found");
    }

    @GetMapping("/exists/{id}")
    @Operation(summary = "Exists", description = "Checks if a test cache key exists")
    public ResponseEntity<String> exists(@PathVariable String id) {
        boolean exists = cacheService.exists("test:" + id);
        return ResponseEntity.ok(exists ? "✅ Key exists" : "❌ Key missing");
    }

    @DeleteMapping("/delete/{id}")
    @Operation(summary = "Delete key", description = "Deletes a test cache key")
    public ResponseEntity<String> delete(@PathVariable String id) {
        cacheService.delete("test:" + id);
        return ResponseEntity.ok("🧹 Deleted key test:" + id);
    }
}
