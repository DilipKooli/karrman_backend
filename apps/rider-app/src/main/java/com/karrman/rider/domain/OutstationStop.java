package com.karrman.rider.domain;

import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.type.SqlTypes;

import java.time.Instant;
import java.util.Map;
import java.util.UUID;

@Getter @Setter
@NoArgsConstructor @AllArgsConstructor @Builder
@Entity
@Table(
        name = "outstation_stop",
        schema = "atlas_app",
        uniqueConstraints = {
                @UniqueConstraint(name = "uq_outstation_stop_req_order", columnNames = {"search_request_id", "stop_order"})
        },
        indexes = {
                @Index(name = "idx_outstation_stop_req", columnList = "search_request_id")
        }
)
public class OutstationStop {

    @Id
    @Column(name = "id", nullable = false, updatable = false)
    private UUID id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "search_request_id", nullable = false)
    private SearchRequest searchRequest;

    @Column(name = "stop_order", nullable = false)
    private Short stopOrder;

    @Column(name = "stop_address", nullable = false)
    private String stopAddress;

    @Column(name = "stop_lat") private Double stopLat;
    @Column(name = "stop_lon") private Double stopLon;

    @Column(name = "stop_place_id")
    private String stopPlaceId;

    @JdbcTypeCode(SqlTypes.JSON)
    @Column(name = "stop_geo", columnDefinition = "jsonb")
    private Map<String, Object> stopGeo;

    @CreationTimestamp
    @Column(name = "created_at", updatable = false)
    private Instant createdAt;
}
