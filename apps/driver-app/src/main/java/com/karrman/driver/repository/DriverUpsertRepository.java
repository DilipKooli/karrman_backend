package com.karrman.driver.repository;

import com.karrman.driver.domain.Driver;
import com.karrman.driver.enums.DriverStatus;
import org.springframework.jdbc.core.DataClassRowMapper;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Repository;

import java.sql.Timestamp;
import java.time.OffsetDateTime;
import java.time.ZoneOffset;
import java.util.UUID;

@Repository
public class DriverUpsertRepository {

    private final JdbcTemplate jdbc;

    public DriverUpsertRepository(JdbcTemplate jdbc) {
        this.jdbc = jdbc;
    }

    /**
     * Create or update by unique phone. Returns the resulting row.
     * If row exists, we leave the existing name unless a non-null name is provided.
     */
    public Driver upsertByPhone(String phone, String nameOrNull, String regionOrNull) {
        UUID id = UUID.randomUUID();
        String fallbackName = (nameOrNull == null || nameOrNull.isBlank())
                ? maskNameFromPhone(phone) : nameOrNull;

        // NOTE: keep status unchanged on conflict; just update name if provided
        String sql = """
            INSERT INTO atlas_driver_offer_bpp.driver
                (id, name, phone, region, status, created_at, updated_at)
            VALUES
                (?, ?, ?, ?, ?, ?, ?)
            ON CONFLICT (phone) DO UPDATE SET
                name = COALESCE(EXCLUDED.name, atlas_driver_offer_bpp.driver.name),
                region = COALESCE(EXCLUDED.region, atlas_driver_offer_bpp.driver.region),
                updated_at = EXCLUDED.updated_at
            RETURNING id, name, phone, region, status, created_at, updated_at
        """;

        OffsetDateTime now = OffsetDateTime.now(ZoneOffset.UTC);
        return jdbc.queryForObject(
                sql,
                new DataClassRowMapper<>(Driver.class),
                id, fallbackName, phone, regionOrNull, DriverStatus.OFFLINE.name(),
                Timestamp.from(now.toInstant()), Timestamp.from(now.toInstant())
        );
    }

    private String maskNameFromPhone(String phone) {
        String last4 = phone.length() >= 4 ? phone.substring(phone.length() - 4) : phone;
        return "Driver " + last4;
    }
}
