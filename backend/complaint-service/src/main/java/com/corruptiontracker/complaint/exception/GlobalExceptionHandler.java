
package com.corruptiontracker.complaint.exception;

import jakarta.servlet.http.HttpServletRequest;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.core.AuthenticationException;
import org.springframework.validation.FieldError;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import java.time.Instant;
import java.util.HashMap;
import java.util.Map;

@Slf4j
@RestControllerAdvice
public class GlobalExceptionHandler {

    @ExceptionHandler(ComplaintNotFoundException.class)
    public ResponseEntity<Map<String, Object>> notFound(
            ComplaintNotFoundException ex, HttpServletRequest req) {
        return build(
                HttpStatus.NOT_FOUND,
                "NOT_FOUND",
                ex.getMessage(),
                req.getRequestURI()
        );
    }

    @ExceptionHandler(UnauthorizedComplaintAccessException.class)
    public ResponseEntity<Map<String, Object>> unauthorized(
            UnauthorizedComplaintAccessException ex, HttpServletRequest req) {
        return build(
                HttpStatus.FORBIDDEN,
                "FORBIDDEN",
                ex.getMessage(),
                req.getRequestURI()
        );
    }

    @ExceptionHandler(InvalidStatusTransitionException.class)
    public ResponseEntity<Map<String, Object>> invalidTransition(
            InvalidStatusTransitionException ex, HttpServletRequest req) {
        return build(
                HttpStatus.BAD_REQUEST,
                "INVALID_TRANSITION",
                ex.getMessage(),
                req.getRequestURI()
        );
    }

    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<Map<String, Object>> validation(
            MethodArgumentNotValidException ex, HttpServletRequest req) {

        Map<String, String> fields = new HashMap<>();

        for (FieldError e : ex.getBindingResult().getFieldErrors()) {
            fields.put(e.getField(), e.getDefaultMessage());
        }

        Map<String, Object> body = new HashMap<>();
        body.put("timestamp", Instant.now().toString());
        body.put("status", 400);
        body.put("error", "VALIDATION_ERROR");
        body.put("message", "Validation failed");
        body.put("path", req.getRequestURI());
        body.put("fields", fields);

        return ResponseEntity.badRequest().body(body);
    }

    @ExceptionHandler(AuthenticationException.class)
    public ResponseEntity<Map<String, Object>> auth(
            AuthenticationException ex, HttpServletRequest req) {
        return build(
                HttpStatus.UNAUTHORIZED,
                "UNAUTHORIZED",
                "Authentication required",
                req.getRequestURI()
        );
    }

    @ExceptionHandler(AccessDeniedException.class)
    public ResponseEntity<Map<String, Object>> denied(
            AccessDeniedException ex, HttpServletRequest req) {
        return build(
                HttpStatus.FORBIDDEN,
                "FORBIDDEN",
                "Access denied",
                req.getRequestURI()
        );
    }

    @ExceptionHandler(Exception.class)
    public ResponseEntity<Map<String, Object>> generic(
            Exception ex, HttpServletRequest req) {

        log.error(
                "Unhandled exception on request: {} {}",
                req.getMethod(),
                req.getRequestURI(),
                ex
        );

        return build(
                HttpStatus.INTERNAL_SERVER_ERROR,
                "INTERNAL_ERROR",
                "An unexpected error occurred",
                req.getRequestURI()
        );
    }

    private ResponseEntity<Map<String, Object>> build(
            HttpStatus status,
            String error,
            String message,
            String path) {

        Map<String, Object> body = new HashMap<>();
        body.put("timestamp", Instant.now().toString());
        body.put("status", status.value());
        body.put("error", error);
        body.put("message", message);
        body.put("path", path);

        return ResponseEntity.status(status).body(body);
    }
}
