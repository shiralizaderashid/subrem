package com.subrem.subrem_backend.controller;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import java.util.Map;

@RestControllerAdvice
public class GlobalExceptionHandler {

    @ExceptionHandler(BadCredentialsException.class)
    public ResponseEntity<Map<String, String>> handleBadCredentials(BadCredentialsException e) {
        return ResponseEntity
                .status(HttpStatus.UNAUTHORIZED)
                .body(Map.of("message", "Invalid email or password"));
    }

    @ExceptionHandler(RuntimeException.class)
    public ResponseEntity<Map<String, String>> handleAuthErrors(RuntimeException e) {
        String msg = e.getMessage();
        if (msg != null && (msg.contains("Invalid") || msg.contains("not found") || msg.contains("already registered"))) {
            HttpStatus status = msg.contains("already registered") ? HttpStatus.CONFLICT : HttpStatus.UNAUTHORIZED;
            return ResponseEntity.status(status).body(Map.of("message", msg));
        }
        throw e;
    }
}
