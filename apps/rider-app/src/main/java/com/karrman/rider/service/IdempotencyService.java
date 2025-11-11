package com.karrman.rider.service;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.karrman.rider.domain.IdempotencyKey;
import com.karrman.rider.repository.IdempotencyKeyRepository;
import org.springframework.dao.TransientDataAccessException;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.time.Instant;
import java.util.Optional;
import java.util.UUID;
import java.util.function.Supplier;

@Service
public class IdempotencyService {

    private final IdempotencyKeyRepository repo;
    private final ObjectMapper mapper;

    public IdempotencyService(IdempotencyKeyRepository repo, ObjectMapper mapper) {
        this.repo = repo;
        this.mapper = mapper;
    }

    /**
     * Run an operation with idempotent safety.
     * Handles retries, transient vs permanent failures, and caching.
     */
    @Transactional
    public <T> T run(String endpoint, String requestId, Class<T> responseType, Supplier<T> logic) {
        if (requestId == null || requestId.isBlank()) {
            requestId = UUID.randomUUID().toString();
        }

        UUID keyUuid = UUID.fromString(requestId);
        Optional<IdempotencyKey> existingOpt = repo.findById(keyUuid);

        if (existingOpt.isPresent()) {
            IdempotencyKey existing = existingOpt.get();

            switch (existing.getStatus()) {
                case "COMPLETED":
                    return deserialize(existing.getResponseJson(), responseType);

                case "FAILED":
                    throw new ResponseStatusException(HttpStatus.BAD_REQUEST,
                            "Previous attempt failed: " + existing.getErrorMessage());

                case "IN_PROGRESS":
                    throw new ResponseStatusException(HttpStatus.CONFLICT,
                            "Request already in progress, please retry later.");

                case "RETRYABLE":
                    repo.delete(existing);
                    break; // proceed with fresh run
            }
        }

        // Create record
        IdempotencyKey key = new IdempotencyKey(keyUuid, endpoint);
        repo.save(key);

        try {
            T response = logic.get();

            key.setStatus("COMPLETED");
            key.setResponseJson(mapper.writeValueAsString(response));
            key.setLastUpdated(Instant.now());
            repo.save(key);

            return response;

        } catch (TransientDataAccessException e) {
            key.setStatus("RETRYABLE");
            key.setErrorMessage(e.getMessage());
            key.setLastUpdated(Instant.now());
            repo.save(key);
            throw new ResponseStatusException(HttpStatus.SERVICE_UNAVAILABLE,
                    "Transient error — retry allowed", e);

        } catch (ResponseStatusException e) {
            key.setStatus("FAILED");
            key.setErrorMessage(e.getReason());
            key.setLastUpdated(Instant.now());
            repo.save(key);
            throw e;

        } catch (Exception e) {
            key.setStatus("FAILED");
            key.setErrorMessage(e.getMessage());
            key.setLastUpdated(Instant.now());
            repo.save(key);
            throw new ResponseStatusException(HttpStatus.INTERNAL_SERVER_ERROR,
                    "Fatal error: " + e.getMessage(), e);
        }
    }

    private <T> T deserialize(String json, Class<T> clazz) {
        try {
            return mapper.readValue(json, clazz);
        } catch (Exception e) {
            throw new ResponseStatusException(HttpStatus.INTERNAL_SERVER_ERROR, "Deserialization failed", e);
        }
    }
}
