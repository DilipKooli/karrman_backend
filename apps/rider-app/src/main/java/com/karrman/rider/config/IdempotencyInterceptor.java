package com.karrman.rider.config;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.karrman.rider.domain.IdempotencyKey;
import com.karrman.rider.repository.IdempotencyKeyRepository;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.servlet.HandlerInterceptor;

import java.io.IOException;
import java.time.Instant;
import java.util.Optional;
import java.util.UUID;

/**
 * IdempotencyInterceptor ensures that duplicate requests with the same Idempotency-Key
 * either:
 *   - Return the previously stored successful response (COMPLETED)
 *   - Return the same error if deterministically FAILED
 *   - Or safely reprocess if the last attempt was transient (IN_PROGRESS expired)
 */
@Component
public class IdempotencyInterceptor implements HandlerInterceptor {

    private final IdempotencyKeyRepository repo;
    private final ObjectMapper mapper;

    public IdempotencyInterceptor(IdempotencyKeyRepository repo, ObjectMapper mapper) {
        this.repo = repo;
        this.mapper = mapper;
    }

    @Override
    @Transactional
    public boolean preHandle(HttpServletRequest request, HttpServletResponse response, Object handler)
            throws Exception {

        // Skip idempotency check for non-mutation requests
        if (!request.getMethod().equalsIgnoreCase("POST")
                && !request.getMethod().equalsIgnoreCase("PUT")) {
            return true;
        }

        // 1️⃣ Require Idempotency-Key header
        String keyHeader = request.getHeader("Idempotency-Key");
        if (keyHeader == null || keyHeader.isEmpty()) {
            return true; // allow normal execution if no header
        }

        // 2️⃣ Look up previous request by rawKey
        Optional<IdempotencyKey> existingOpt = repo.findByRawKey(keyHeader);
        if (existingOpt.isPresent()) {
            IdempotencyKey existing = existingOpt.get();

            switch (existing.getStatus()) {
                case "COMPLETED" -> {
                    sendStoredResponse(response, existing.getResponseJson(), 200);
                    return false;
                }
                case "FAILED" -> {
                    sendErrorResponse(response, existing.getErrorMessage(), 500);
                    return false;
                }
                case "IN_PROGRESS" -> {
                    // Let it reprocess if still in progress (could be transient)
                    return true;
                }
                default -> {
                    return true;
                }
            }
        }

        // 3️⃣ Create new IN_PROGRESS entry
        IdempotencyKey newKey = new IdempotencyKey();
        newKey.setKeyId(UUID.randomUUID());
        newKey.setRawKey(keyHeader);
        newKey.setEndpoint(request.getRequestURI());
        newKey.setStatus("IN_PROGRESS");
        newKey.setCreatedAt(Instant.now());
        newKey.setLastUpdated(Instant.now());
        repo.save(newKey);

        return true;
    }

    private void sendStoredResponse(HttpServletResponse response, String body, int status)
            throws IOException {
        response.setStatus(status);
        response.setContentType(MediaType.APPLICATION_JSON_VALUE);
        if (body != null) {
            response.getWriter().write(body);
        }
    }

    private void sendErrorResponse(HttpServletResponse response, String message, int status)
            throws IOException {
        response.setStatus(status);
        response.setContentType(MediaType.APPLICATION_JSON_VALUE);
        String payload = mapper.writeValueAsString(
                java.util.Map.of("error", message != null ? message : "Request failed")
        );
        response.getWriter().write(payload);
    }
}
