package com.karrman.driver.domain;

import jakarta.persistence.*;
import java.time.OffsetDateTime;
import java.time.ZoneOffset;
import java.util.UUID;

@Entity
@Table(name = "driver_earning", schema = "atlas_driver_offer_bpp",
        indexes = {@Index(name = "idx_earn_driver", columnList = "driver_id"),
                @Index(name = "idx_earn_captured_at", columnList = "captured_at")})
public class DriverEarning {

    @Id
    private UUID id;

    @Column(name = "driver_id", nullable = false)
    private UUID driverId;

    @Column(name = "trip_id")
    private UUID tripId;

    @Column(name = "amount_minor", nullable = false)
    private long amountMinor;

    @Column(nullable = false, length = 3)
    private String currency = "INR";

    @Column(nullable = false, length = 20)
    private String status = "CAPTURED";

    @Column(name = "captured_at", nullable = false)
    private OffsetDateTime capturedAt = OffsetDateTime.now(ZoneOffset.UTC);

    @Column(name = "created_at", updatable = false, insertable = false)
    private OffsetDateTime createdAt;

    @PrePersist
    void prePersist() {
        if (id == null) id = UUID.randomUUID();
        if (createdAt == null) createdAt = OffsetDateTime.now(ZoneOffset.UTC);
    }

    // getters/setters
    public UUID getId(){ return id; }
    public void setId(UUID id){ this.id = id; }
    public UUID getDriverId(){ return driverId; }
    public void setDriverId(UUID driverId){ this.driverId = driverId; }
    public UUID getTripId(){ return tripId; }
    public void setTripId(UUID tripId){ this.tripId = tripId; }
    public long getAmountMinor(){ return amountMinor; }
    public void setAmountMinor(long amountMinor){ this.amountMinor = amountMinor; }
    public String getCurrency(){ return currency; }
    public void setCurrency(String currency){ this.currency = currency; }
    public String getStatus(){ return status; }
    public void setStatus(String status){ this.status = status; }
    public OffsetDateTime getCapturedAt(){ return capturedAt; }
    public void setCapturedAt(OffsetDateTime capturedAt){ this.capturedAt = capturedAt; }
    public OffsetDateTime getCreatedAt(){ return createdAt; }
}
