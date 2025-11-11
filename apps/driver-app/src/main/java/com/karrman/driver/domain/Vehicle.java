package com.karrman.driver.domain;

import jakarta.persistence.*;
import java.time.OffsetDateTime;
import java.time.ZoneOffset;
import java.util.UUID;

@Entity
@Table(name = "vehicle", schema = "atlas_driver_offer_bpp")
public class Vehicle {

    @Id
    private UUID id;

    @Column(name = "driver_id", nullable = false)
    private UUID driverId;

    @Column(name = "registration_number", unique = true, length = 32)
    private String registrationNumber;

    @Column(length = 80)
    private String model;

    @Column(length = 40)
    private String color;

    @Column(name = "rc_number", length = 64)
    private String rcNumber;

    @Column(name = "insurance_valid_till")
    private java.time.LocalDate insuranceValidTill;

    @Column(name = "created_at", updatable = false, insertable = false)
    private OffsetDateTime createdAt;

    @Column(name = "updated_at", insertable = false)
    private OffsetDateTime updatedAt;

    @PrePersist
    void prePersist() {
        if (id == null) id = UUID.randomUUID();
        if (createdAt == null) createdAt = OffsetDateTime.now(ZoneOffset.UTC);
        if (updatedAt == null) updatedAt = createdAt;
    }

    @PreUpdate
    void preUpdate() { updatedAt = OffsetDateTime.now(ZoneOffset.UTC); }

    // getters/setters
    public UUID getId(){ return id; }
    public void setId(UUID id){ this.id = id; }
    public UUID getDriverId(){ return driverId; }
    public void setDriverId(UUID driverId){ this.driverId = driverId; }
    public String getRegistrationNumber(){ return registrationNumber; }
    public void setRegistrationNumber(String registrationNumber){ this.registrationNumber = registrationNumber; }
    public String getModel(){ return model; }
    public void setModel(String model){ this.model = model; }
    public String getColor(){ return color; }
    public void setColor(String color){ this.color = color; }
    public String getRcNumber(){ return rcNumber; }
    public void setRcNumber(String rcNumber){ this.rcNumber = rcNumber; }
    public java.time.LocalDate getInsuranceValidTill(){ return insuranceValidTill; }
    public void setInsuranceValidTill(java.time.LocalDate d){ this.insuranceValidTill = d; }
    public OffsetDateTime getCreatedAt(){ return createdAt; }
    public OffsetDateTime getUpdatedAt(){ return updatedAt; }
}
