package com.karrman.driver.domain;

import jakarta.persistence.*;
import java.time.OffsetDateTime;
import java.time.ZoneOffset;
import java.util.UUID;

@Entity
@Table(name = "driver_availability", schema = "atlas_driver_offer_bpp")
public class DriverAvailability {

    @Id
    @Column(name = "driver_id")
    private UUID driverId; // one-to-one row keyed by driverId

    @Column
    private Double lat;

    @Column
    private Double lon;

    @Column(name = "is_active", nullable = false)
    private boolean active;

    @Column(name = "updated_at", insertable = false)
    private OffsetDateTime updatedAt;

    @PrePersist
    @PreUpdate
    void touch() { updatedAt = OffsetDateTime.now(ZoneOffset.UTC); }

    // getters/setters
    public UUID getDriverId(){ return driverId; }
    public void setDriverId(UUID driverId){ this.driverId = driverId; }
    public Double getLat(){ return lat; }
    public void setLat(Double lat){ this.lat = lat; }
    public Double getLon(){ return lon; }
    public void setLon(Double lon){ this.lon = lon; }
    public boolean isActive(){ return active; }
    public void setActive(boolean active){ this.active = active; }
    public OffsetDateTime getUpdatedAt(){ return updatedAt; }
}
