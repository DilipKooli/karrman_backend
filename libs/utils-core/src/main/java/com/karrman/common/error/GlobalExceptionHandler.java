package com.karrman.common.error;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.jdbc.support.SQLErrorCodeSQLExceptionTranslator;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import java.sql.SQLException;
import java.util.HashMap;
import java.util.Map;

@RestControllerAdvice(basePackages = "com.karrman")
public class GlobalExceptionHandler {

    private static final Logger log = LoggerFactory.getLogger(GlobalExceptionHandler.class);

    private ResponseEntity<Map<String, Object>> buildResponse(HttpStatus status, String message) {
        Map<String, Object> body = new HashMap<>();
        body.put("status", status.value());
        body.put("error", status.getReasonPhrase());
        body.put("message", message);
        return ResponseEntity.status(status).body(body);
    }

    // --- Handle Database Constraint / SQL Errors ---
    @ExceptionHandler(DataIntegrityViolationException.class)
    public ResponseEntity<Map<String, Object>> handleDataIntegrity(DataIntegrityViolationException ex) {
        Throwable rootCause = getRootCause(ex);
        String sqlState = extractSqlState(rootCause);

        String message = switch (sqlState) {
            case "23503" -> "Referenced record not found (foreign key violation).";
            case "23505" -> "Duplicate entry detected (unique constraint violation).";
            case "23502" -> "A required field was missing (null constraint violation).";
            case "22001" -> "Data too long for field (string truncation).";
            case "22003" -> "Numeric value out of range.";
            default -> "Database constraint violated. Please check input or related records.";
        };

        log.error("SQLState={} message={}", sqlState, rootCause.getMessage());
        return buildResponse(HttpStatus.BAD_REQUEST, message);
    }

    private Throwable getRootCause(Throwable ex) {
        Throwable cause = ex;
        while (cause.getCause() != null && cause.getCause() != cause) {
            cause = cause.getCause();
        }
        return cause;
    }

    private String extractSqlState(Throwable cause) {
        if (cause instanceof SQLException sqlEx) {
            return sqlEx.getSQLState();
        }
        return null;
    }
}
