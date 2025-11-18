//package com.karrman.rider.domain;
//
//import jakarta.persistence.*;
//import java.time.Instant;
//import java.util.UUID;
//
//@Entity
//@Table(name = "search_request", schema = "atlas_app")
//public class SearchRequest {
//
//    @Id
//    @GeneratedValue
//    private UUID id;
//
//    @Column(name = "rider_id", nullable = false)
//    private UUID riderId;
//
//    @Column(name = "from_location")
//    private String fromLocation;
//
//    @Column(name = "to_location")
//    private String toLocation;
//
//    @Column(name = "from_lat")
//    private Double fromLat;
//
//    @Column(name = "from_lon")
//    private Double fromLon;
//
//    @Column(name = "to_lat")
//    private Double toLat;
//
//    @Column(name = "to_lon")
//    private Double toLon;
//
//    @Column(name = "distance")
//    private Double distance;
//
//    @Column(name = "valid_till")
//    private Instant validTill;
//
//    @Column(name = "created_at")
//    private Instant createdAt = Instant.now();
//
//    // --- Getters & Setters ---
//    public UUID getId() { return id; }
//    public void setId(UUID id) { this.id = id; }
//
//    public UUID getRiderId() { return riderId; }
//    public void setRiderId(UUID riderId) { this.riderId = riderId; }
//
//    public String getFromLocation() { return fromLocation; }
//    public void setFromLocation(String fromLocation) { this.fromLocation = fromLocation; }
//
//    public String getToLocation() { return toLocation; }
//    public void setToLocation(String toLocation) { this.toLocation = toLocation; }
//
//    public Double getFromLat() { return fromLat; }
//    public void setFromLat(Double fromLat) { this.fromLat = fromLat; }
//
//    public Double getFromLon() { return fromLon; }
//    public void setFromLon(Double fromLon) { this.fromLon = fromLon; }
//
//    public Double getToLat() { return toLat; }
//    public void setToLat(Double toLat) { this.toLat = toLat; }
//
//    public Double getToLon() { return toLon; }
//    public void setToLon(Double toLon) { this.toLon = toLon; }
//
//    public Double getDistance() { return distance; }
//    public void setDistance(Double distance) { this.distance = distance; }
//
//    public Instant getValidTill() { return validTill; }
//    public void setValidTill(Instant validTill) { this.validTill = validTill; }
//
//    public Instant getCreatedAt() { return createdAt; }
//    public void setCreatedAt(Instant createdAt) { this.createdAt = createdAt; }
//}


//package com.karrman.rider.domain;
//import jakarta.persistence.*;
//import lombok.*;
//import org.hibernate.annotations.CreationTimestamp;
//import org.hibernate.annotations.JdbcTypeCode;
//import org.hibernate.type.SqlTypes;
//
//import java.math.BigDecimal;
//import java.time.Instant;
//import java.util.List;
//import java.util.Map;
//import java.util.UUID;
//
//@Getter @Setter
//@NoArgsConstructor @AllArgsConstructor @Builder
//@Entity
//@Table(
//        name = "search_request",
//        schema = "atlas_app",
//        indexes = {
//                @Index(name = "idx_search_request_trip_type_jpa", columnList = "trip_type"),
//                @Index(name = "idx_search_request_scheduled_jpa", columnList = "scheduled_at"),
//                @Index(name = "idx_search_request_eta_jpa", columnList = "eta_minutes")
//        }
//)
//public class SearchRequest {
//    @Id
//    @Column(name = "id", nullable = false, updatable = false)
//    private UUID id;
//
//    @Column(name = "rider_id", nullable = false)
//    private UUID riderId;
//
//    // Existing columns (renamed to friendlier Java names)
//    @Column(name = "from_location")
//    private String fromLocation;
//
//    @Column(name = "to_location")
//    private String toLocation;
//
//    @Column(name = "from_lat") private Double fromLat;
//    @Column(name = "from_lon") private Double fromLon;
//    @Column(name = "to_lat")   private Double toLat;
//    @Column(name = "to_lon")   private Double toLon;
//
//    @Column(name = "distance")
//    private Double distance;
//
//    @Column(name = "valid_till")
//    private Instant validTill;
//
//    @CreationTimestamp
//    @Column(name = "created_at", updatable = false)
//    private Instant createdAt;
//
//    // New “trip intent” fields
//    @Column(name = "trip_type", length = 16)
//    private String tripType; // regular|airport|outstation
//
//    @Column(name = "scheduled_at")
//    private Instant scheduledAt;
//
//    @Column(name = "pickup_place_id")
//    private String pickupPlaceId;
//
//    @Column(name = "drop_place_id")
//    private String dropPlaceId;
//
//    @Column(name = "eta_minutes")
//    private Integer etaMinutes;
//
//    @Column(name = "airport_option", length = 4)
//    private String airportOption; // to|from
//
//    @JdbcTypeCode(SqlTypes.JSON)
//    @Column(name = "pickup_geo", columnDefinition = "jsonb")
//    private Map<String, Object> pickupGeo;  // GeoJSON {type,coordinates}
//
//    @JdbcTypeCode(SqlTypes.JSON)
//    @Column(name = "drop_geo", columnDefinition = "jsonb")
//    private Map<String, Object> dropGeo;    // GeoJSON {type,coordinates}
//
//    @Column(name = "fare_hint", precision = 10, scale = 2)
//    private BigDecimal fareHint;
//
//    // Outstation stops (if any)
//    @OneToMany(mappedBy = "searchRequest", cascade = CascadeType.ALL, orphanRemoval = true, fetch = FetchType.LAZY)
//    @OrderBy("stopOrder ASC")
//    private List<OutstationStop> stops;
//}

package com.karrman.rider.domain;

import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.type.SqlTypes;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.List;
import java.util.Map;
import java.util.UUID;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
@Entity
@Table(
        name = "search_request",
        schema = "atlas_app",
        indexes = {
                @Index(name = "idx_search_request_trip_type_jpa", columnList = "trip_type"),
                @Index(name = "idx_search_request_scheduled_jpa", columnList = "scheduled_at"),
                @Index(name = "idx_search_request_eta_jpa", columnList = "eta_minutes")
        }
)
public class SearchRequest {

    @Id
    @Column(name = "id", nullable = false, updatable = false)
    private UUID id;

    @Column(name = "rider_id", nullable = false)
    private UUID riderId;

    @Column(name = "from_location")
    private String fromLocation;

    @Column(name = "to_location")
    private String toLocation;

    @Column(name = "from_lat")
    private Double fromLat;

    @Column(name = "from_lon")
    private Double fromLon;

    @Column(name = "to_lat")
    private Double toLat;

    @Column(name = "to_lon")
    private Double toLon;

    @Column(name = "distance")
    private Double distance;

    @Column(name = "valid_till")
    private Instant validTill;

    @CreationTimestamp
    @Column(name = "created_at", updatable = false)
    private Instant createdAt;

    // ------------------- Trip Intent Enhancements ------------------- //

    @Column(name = "trip_type", length = 16)
    private String tripType; // regular|airport|outstation

    @Column(name = "scheduled_at")
    private Instant scheduledAt;

    @Column(name = "pickup_place_id")
    private String pickupPlaceId;

    @Column(name = "drop_place_id")
    private String dropPlaceId;

    @Column(name = "eta_minutes")
    private Integer etaMinutes;

    @Column(name = "airport_option", length = 4)
    private String airportOption; // to|from

    @JdbcTypeCode(SqlTypes.JSON)
    @Column(name = "pickup_geo", columnDefinition = "jsonb")
    private Map<String, Object> pickupGeo;

    @JdbcTypeCode(SqlTypes.JSON)
    @Column(name = "drop_geo", columnDefinition = "jsonb")
    private Map<String, Object> dropGeo;

    @Column(name = "fare_hint", precision = 10, scale = 2)
    private BigDecimal fareHint;

    // ------------------- 🆕 Round-trip / One-way ------------------- //

    @Builder.Default
    @Column(name = "is_round_trip")
    private boolean roundTrip = false;

    @Column(name = "total_distance")
    private Double totalDistance; // provided by frontend for round trip

    @Column(name = "round_trip_discount", precision = 4, scale = 2)
    private BigDecimal roundTripDiscount; // persisted for auditing (optional)

    @Column(name = "one_way_premium", precision = 4, scale = 2)
    private BigDecimal oneWayPremium; // persisted for auditing (optional)

    // ------------------- Stops (Outstation) ------------------- //

    @OneToMany(mappedBy = "searchRequest", cascade = CascadeType.ALL, orphanRemoval = true, fetch = FetchType.LAZY)
    @OrderBy("stopOrder ASC")
    private List<OutstationStop> stops;


}
