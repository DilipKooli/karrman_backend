package com.karrman.rider.repository;

import com.karrman.rider.domain.Rider;
import org.springframework.jdbc.core.DataClassRowMapper;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Repository;

import java.sql.Timestamp;
import java.time.OffsetDateTime;
import java.time.ZoneOffset;
import java.util.UUID;

@Repository
public class RiderUpsertRepository {

    private final JdbcTemplate jdbc;

    public RiderUpsertRepository(JdbcTemplate jdbc) {
        this.jdbc = jdbc;
    }

    public Rider upsertByPhone(String phone, String nameOrNull) {
        UUID id = UUID.randomUUID();
        String safeName = (nameOrNull == null || nameOrNull.isBlank())
                ? maskName(phone) : nameOrNull;

        String sql = """
            INSERT INTO atlas_app.rider
                (id, name, phone_number, created_at)
            VALUES (?, ?, ?, ?)
            ON CONFLICT (phone_number)
            DO UPDATE SET
                name = COALESCE(EXCLUDED.name, atlas_app.rider.name),
                created_at = atlas_app.rider.created_at
            RETURNING id, name, phone_number, email, created_at
        """;

        OffsetDateTime now = OffsetDateTime.now(ZoneOffset.UTC);
        return jdbc.queryForObject(
                sql,
                new DataClassRowMapper<>(Rider.class),
                id, safeName, phone, Timestamp.from(now.toInstant())
        );
    }

    private String maskName(String phone) {
        String last4 = phone.length() >= 4 ? phone.substring(phone.length() - 4) : phone;
        return "Rider " + last4;
    }
}
