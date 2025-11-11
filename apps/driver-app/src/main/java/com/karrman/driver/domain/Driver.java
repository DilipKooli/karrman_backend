package com.karrman.driver.domain;

import com.karrman.driver.enums.DriverStatus;
import jakarta.persistence.*;
import java.time.OffsetDateTime;
import java.time.ZoneOffset;
import java.util.UUID;

@Entity
@Table(name = "driver", schema = "atlas_driver_offer_bpp",
        indexes = { @Index(name = "idx_driver_phone", columnList = "phone") })
public class Driver {

    @Id
    @Column(nullable = false, updatable = false)
    private UUID id;

    @Column(nullable = false, length = 120)
    private String name;

    @Column(nullable = false, unique = true, length = 20)
    private String phone;

    @Column(length = 80)
    private String region;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private DriverStatus status = DriverStatus.OFFLINE;

    @Column(name = "created_at", updatable = false, insertable = false)
    private OffsetDateTime createdAt;

    @Column(name = "updated_at", insertable = false)
    private OffsetDateTime updatedAt;

    public Driver(Object o, Object o1, String s, Object o2, Object o3) {
    }

    public Driver() {

    }

    @PrePersist
    void prePersist() {
        if (id == null) id = UUID.randomUUID();
        if (createdAt == null) createdAt = OffsetDateTime.now(ZoneOffset.UTC);
        if (updatedAt == null) updatedAt = createdAt;
    }

    @PreUpdate
    void preUpdate() {
        updatedAt = OffsetDateTime.now(ZoneOffset.UTC);
    }

    // getters/setters
    public UUID getId() { return id; }
    public void setId(UUID id) { this.id = id; }
    public String getName() { return name; }
    public void setName(String name){ this.name = name; }
    public String getPhone(){ return phone; }
    public void setPhone(String phone){ this.phone = phone; }
    public String getRegion(){ return region; }
    public void setRegion(String region){ this.region = region; }
    public DriverStatus getStatus(){ return status; }
    public void setStatus(DriverStatus status){ this.status = status; }
    public OffsetDateTime getCreatedAt(){ return createdAt; }
    public OffsetDateTime getUpdatedAt(){ return updatedAt; }
}
