package com.karrman.rider.domain;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonIncludeProperties;
import jakarta.persistence.*;
import java.math.BigDecimal;
import java.time.Instant;
import java.util.UUID;

@Entity
@Table(name = "quote", schema = "atlas_app")
@JsonIgnoreProperties({"hibernateLazyInitializer", "handler", "request"})
public class Quote {

    @Id
    @GeneratedValue
    private UUID id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "request_id")
    private SearchRequest request;

    @Column(name = "estimated_fare", precision = 10, scale = 2)
    private BigDecimal estimatedFare;

    @Column(name = "vehicle_service_tier_type")
    private String vehicleServiceTierType;

    @Column(name = "valid_till")
    private Instant validTill;

    @Column(name = "created_at")
    private Instant createdAt = Instant.now();

    @Column(name = "provider_id")
    private String providerId;

    @Column(name = "provider_name")
    private String providerName;

    // --- Getters & Setters ---
    public UUID getId() { return id; }
    public void setId(UUID id) { this.id = id; }

    public SearchRequest getRequest() { return request; }
    public void setRequest(SearchRequest request) { this.request = request; }

    public BigDecimal getEstimatedFare() { return estimatedFare; }
    public void setEstimatedFare(BigDecimal estimatedFare) { this.estimatedFare = estimatedFare; }

    public String getVehicleServiceTierType() { return vehicleServiceTierType; }
    public void setVehicleServiceTierType(String vehicleServiceTierType) { this.vehicleServiceTierType = vehicleServiceTierType; }

    public Instant getValidTill() { return validTill; }
    public void setValidTill(Instant validTill) { this.validTill = validTill; }

    public Instant getCreatedAt() { return createdAt; }
    public void setCreatedAt(Instant createdAt) { this.createdAt = createdAt; }

    public String getProviderId() { return providerId; }
    public void setProviderId(String providerId) { this.providerId = providerId; }

    public String getProviderName() { return providerName; }
    public void setProviderName(String providerName) { this.providerName = providerName; }
}
