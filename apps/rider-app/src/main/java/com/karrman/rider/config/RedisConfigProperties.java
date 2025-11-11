package com.karrman.rider.config;

import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.stereotype.Component;

@Component
@ConfigurationProperties(prefix = "redis")
public class RedisConfigProperties {
    private String host;
    private int port;
    private long ttlSearchRoutesLoaded = 600;
    private long ttlTrackKey = 300;

    // getters & setters
    public String getHost() { return host; }
    public void setHost(String host) { this.host = host; }
    public int getPort() { return port; }
    public void setPort(int port) { this.port = port; }
    public long getTtlSearchRoutesLoaded() { return ttlSearchRoutesLoaded; }
    public void setTtlSearchRoutesLoaded(long ttlSearchRoutesLoaded) { this.ttlSearchRoutesLoaded = ttlSearchRoutesLoaded; }
    public long getTtlTrackKey() { return ttlTrackKey; }
    public void setTtlTrackKey(long ttlTrackKey) { this.ttlTrackKey = ttlTrackKey; }
}
