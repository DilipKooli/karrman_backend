//package com.karrman.driver.domain;
//
//import com.karrman.driver.enums.TripStatus;
//import jakarta.persistence.*;
//import java.time.OffsetDateTime;
//import java.util.UUID;
//
//@Entity
//@Table(name = "trip_transaction", schema = "atlas_driver_offer_bpp")
//public class TripTransaction {
//    public UUID getBookingId() {
//        return bookingId;
//    }
//
//    public void setBookingId(UUID bookingId) {
//        this.bookingId = bookingId;
//    }
//
//    public UUID getId() {
//        return id;
//    }
//
//    public void setId(UUID id) {
//        this.id = id;
//    }
//
//    public UUID getRiderId() {
//        return riderId;
//    }
//
//    public void setRiderId(UUID riderId) {
//        this.riderId = riderId;
//    }
//
//    public UUID getDriverId() {
//        return driverId;
//    }
//
//    public void setDriverId(UUID driverId) {
//        this.driverId = driverId;
//    }
//
//    public UUID getVehicleId() {
//        return vehicleId;
//    }
//
//    public void setVehicleId(UUID vehicleId) {
//        this.vehicleId = vehicleId;
//    }
//
//    @Id
//    @GeneratedValue(strategy = GenerationType.IDENTITY)
//    private UUID id;
//
//    @Column(name = "booking_id", nullable = false)
//    private UUID bookingId;
//
//    @Column(name = "rider_id", nullable = false)
//    private UUID riderId;
//
//    @Column(name = "driver_id")
//    private UUID driverId;
//
//    @Column(name = "vehicle_id")
//    private UUID vehicleId;
//
//    @Column(name = "route_code")
//    private String routeCode;
//
//    @Enumerated(EnumType.STRING)
//    @Column(name = "status", nullable = false)
//    private TripStatus status = TripStatus.PENDING;
//
//    @Column(name = "start_time")
//    private OffsetDateTime startTime;
//
//    @Column(name = "end_time")
//    private OffsetDateTime endTime;
//
//    @Column(name = "start_lat")
//    private Double startLat;
//
//    @Column(name = "start_lon")
//    private Double startLon;
//
//    @Column(name = "end_lat")
//    private Double endLat;
//
//    @Column(name = "end_lon")
//    private Double endLon;
//
//
//    @Column(name = "distance_meters")
//    private Integer distanceMeters;
//
//    @Column(name = "fare_amount_minor")
//    private Long fareAmountMinor;
//
//    @Column(name = "currency", length = 3)
//    private String currency = "INR";
//
//    @Column(name = "provider_id")
//    private String providerId;
//
//    @Column(name = "created_at", updatable = false, insertable = false)
//    private OffsetDateTime createdAt;
//
//    public String getRouteCode() {
//        return routeCode;
//    }
//
//    public void setRouteCode(String routeCode) {
//        this.routeCode = routeCode;
//    }
//
//    public OffsetDateTime getStartTime() {
//        return startTime;
//    }
//
//    public void setStartTime(OffsetDateTime startTime) {
//        this.startTime = startTime;
//    }
//
//    public TripStatus getStatus() {
//        return status;
//    }
//
//    public void setStatus(TripStatus status) {
//        this.status = status;
//    }
//
//    public OffsetDateTime getEndTime() {
//        return endTime;
//    }
//
//    public void setEndTime(OffsetDateTime endTime) {
//        this.endTime = endTime;
//    }
//
//    public Double getStartLat() {
//        return startLat;
//    }
//
//    public void setStartLat(Double startLat) {
//        this.startLat = startLat;
//    }
//
//    public Double getStartLon() {
//        return startLon;
//    }
//
//    public void setStartLon(Double startLon) {
//        this.startLon = startLon;
//    }
//
//    public Double getEndLat() {
//        return endLat;
//    }
//
//    public void setEndLat(Double endLat) {
//        this.endLat = endLat;
//    }
//
//    public Double getEndLon() {
//        return endLon;
//    }
//
//    public void setEndLon(Double endLon) {
//        this.endLon = endLon;
//    }
//
//    public Integer getDistanceMeters() {
//        return distanceMeters;
//    }
//
//    public void setDistanceMeters(Integer distanceMeters) {
//        this.distanceMeters = distanceMeters;
//    }
//
//    public Long getFareAmountMinor() {
//        return fareAmountMinor;
//    }
//
//    public void setFareAmountMinor(Long fareAmountMinor) {
//        this.fareAmountMinor = fareAmountMinor;
//    }
//
//    public String getCurrency() {
//        return currency;
//    }
//
//    public void setCurrency(String currency) {
//        this.currency = currency;
//    }
//
//    public String getProviderId() {
//        return providerId;
//    }
//
//    public void setProviderId(String providerId) {
//        this.providerId = providerId;
//    }
//
//    public OffsetDateTime getCreatedAt() {
//        return createdAt;
//    }
//
//    public void setCreatedAt(OffsetDateTime createdAt) {
//        this.createdAt = createdAt;
//    }
//
//    public OffsetDateTime getUpdatedAt() {
//        return updatedAt;
//    }
//
//    public void setUpdatedAt(OffsetDateTime updatedAt) {
//        this.updatedAt = updatedAt;
//    }
//
//    @Column(name = "updated_at", insertable = false)
//    private OffsetDateTime updatedAt;
//
//    // getters & setters
//    // (Generate with your IDE or Lombok if you prefer)
//}


package com.karrman.driver.domain;

import com.karrman.driver.enums.TripStatus;
import jakarta.persistence.*;
import org.hibernate.annotations.GenericGenerator;
import org.hibernate.annotations.Type;

import java.time.OffsetDateTime;
import java.util.UUID;

@Entity
@Table(name = "trip_transaction", schema = "atlas_driver_offer_bpp")
public class TripTransaction {

    // ---------- PRIMARY IDENTIFIER ----------
    @Id
    @GeneratedValue(generator = "UUID")
    @GenericGenerator(name = "UUID", strategy = "org.hibernate.id.UUIDGenerator")
    @Column(name = "id", updatable = false, nullable = false, columnDefinition = "uuid")
    private UUID id;

    // ---------- FOREIGN + CROSS-REFS ----------
    @Column(name = "booking_id", nullable = false, columnDefinition = "uuid")
    private UUID bookingId;

    @Column(name = "rider_id", nullable = false, columnDefinition = "uuid")
    private UUID riderId;

    @Column(name = "driver_id", columnDefinition = "uuid")
    private UUID driverId;

    @Column(name = "vehicle_id", columnDefinition = "uuid")
    private UUID vehicleId;

    // ---------- ROUTE / PROVIDER ----------
    @Column(name = "provider_id")
    private String providerId;

    @Column(name = "route_code")
    private String routeCode;

    // ---------- STATUS ----------
    @Enumerated(EnumType.STRING)
    @Column(name = "status", nullable = false)
    private TripStatus status = TripStatus.PENDING;

    // ---------- TIMESTAMPS ----------
    @Column(name = "start_time")
    private OffsetDateTime startTime;

    @Column(name = "end_time")
    private OffsetDateTime endTime;

    @Column(name = "created_at", insertable = false, updatable = false)
    private OffsetDateTime createdAt;

    @Column(name = "updated_at", insertable = false)
    private OffsetDateTime updatedAt;

    // ---------- COORDINATES ----------
    @Column(name = "start_lat")
    private Double startLat;

    @Column(name = "start_lon")
    private Double startLon;

    @Column(name = "end_lat")
    private Double endLat;

    @Column(name = "end_lon")
    private Double endLon;

    // ---------- DISTANCE / FARE ----------
    @Column(name = "distance_meters")
    private Integer distanceMeters;

    @Column(name = "fare_amount_minor")
    private Long fareAmountMinor;

    @Column(name = "currency", length = 3)
    private String currency = "INR";

    // ---------- GETTERS / SETTERS ----------
    public UUID getId() { return id; }
    public void setId(UUID id) { this.id = id; }

    public UUID getBookingId() { return bookingId; }
    public void setBookingId(UUID bookingId) { this.bookingId = bookingId; }

    public UUID getRiderId() { return riderId; }
    public void setRiderId(UUID riderId) { this.riderId = riderId; }

    public UUID getDriverId() { return driverId; }
    public void setDriverId(UUID driverId) { this.driverId = driverId; }

    public UUID getVehicleId() { return vehicleId; }
    public void setVehicleId(UUID vehicleId) { this.vehicleId = vehicleId; }

    public String getProviderId() { return providerId; }
    public void setProviderId(String providerId) { this.providerId = providerId; }

    public String getRouteCode() { return routeCode; }
    public void setRouteCode(String routeCode) { this.routeCode = routeCode; }

    public TripStatus getStatus() { return status; }
    public void setStatus(TripStatus status) { this.status = status; }

    public OffsetDateTime getStartTime() { return startTime; }
    public void setStartTime(OffsetDateTime startTime) { this.startTime = startTime; }

    public OffsetDateTime getEndTime() { return endTime; }
    public void setEndTime(OffsetDateTime endTime) { this.endTime = endTime; }

    public OffsetDateTime getCreatedAt() { return createdAt; }
    public void setCreatedAt(OffsetDateTime createdAt) { this.createdAt = createdAt; }

    public OffsetDateTime getUpdatedAt() { return updatedAt; }
    public void setUpdatedAt(OffsetDateTime updatedAt) { this.updatedAt = updatedAt; }

    public Double getStartLat() { return startLat; }
    public void setStartLat(Double startLat) { this.startLat = startLat; }

    public Double getStartLon() { return startLon; }
    public void setStartLon(Double startLon) { this.startLon = startLon; }

    public Double getEndLat() { return endLat; }
    public void setEndLat(Double endLat) { this.endLat = endLat; }

    public Double getEndLon() { return endLon; }
    public void setEndLon(Double endLon) { this.endLon = endLon; }

    public Integer getDistanceMeters() { return distanceMeters; }
    public void setDistanceMeters(Integer distanceMeters) { this.distanceMeters = distanceMeters; }

    public Long getFareAmountMinor() { return fareAmountMinor; }
    public void setFareAmountMinor(Long fareAmountMinor) { this.fareAmountMinor = fareAmountMinor; }

    public String getCurrency() { return currency; }
    public void setCurrency(String currency) { this.currency = currency; }
}
