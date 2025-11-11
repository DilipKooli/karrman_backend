package com.karrman.rider.payments.domain;

import com.fasterxml.jackson.databind.JsonNode;
import jakarta.persistence.*;
import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.type.SqlTypes;

import java.time.OffsetDateTime;
import java.util.UUID;

@Entity
@Table(name = "payment_transaction", schema = "atlas_app")
public class PaymentTransaction {

    @Id
    @GeneratedValue
    private UUID id;

    @Column(name = "payment_id", nullable = false)
    private UUID paymentId;

    @Column(nullable = false)
    private String type;      // INTENT | CONFIRM | CAPTURE | REFUND | CANCEL | FAILURE

    @Column(nullable = false)
    private String status;    // OK | ERROR

    @Column(name="amount_minor")
    private Long amountMinor;

    private String reason;
    @Column(name = "provider_event")
    private String providerEvent;

    @JdbcTypeCode(SqlTypes.JSON)
    @Column(columnDefinition = "jsonb")
    private JsonNode payload;

    @Column(name = "created_at", updatable = false, insertable = false)
    private OffsetDateTime createdAt;

    /* getters/setters */
    public UUID getId() { return id; }
    public UUID getPaymentId() { return paymentId; }
    public void setPaymentId(UUID paymentId) { this.paymentId = paymentId; }
    public String getType() { return type; }
    public void setType(String type) { this.type = type; }
    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }
    public Long getAmountMinor() { return amountMinor; }
    public void setAmountMinor(Long amountMinor) { this.amountMinor = amountMinor; }
    public String getReason() { return reason; }
    public void setReason(String reason) { this.reason = reason; }
    public String getProviderEvent() { return providerEvent; }
    public void setProviderEvent(String providerEvent) { this.providerEvent = providerEvent; }
    public JsonNode getPayload() { return payload; }
    public void setPayload(JsonNode payload) { this.payload = payload; }
    public OffsetDateTime getCreatedAt() { return createdAt; }
}
