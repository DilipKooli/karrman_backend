package com.karrman.driver.config;

import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.context.annotation.Configuration;

@Configuration
@ConfigurationProperties(prefix = "tracking")
public class TripTrackingProperties {
    /**
     * TTL in seconds for live trip location key in Redis.
     * Default: 120s
     */
    private int liveTtlSeconds = 120;

    public int getLiveTtlSeconds() { return liveTtlSeconds; }
    public void setLiveTtlSeconds(int liveTtlSeconds) { this.liveTtlSeconds = liveTtlSeconds; }
}
