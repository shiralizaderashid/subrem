package com.subrem.subrem_backend.service;

import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Service;

import java.time.Duration;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

/**
 * Stores refresh tokens in Redis (or in-memory when Redis is not available). Supports create, validate, revoke.
 */
@Service
@Slf4j
public class RefreshTokenService {

    private static final String KEY_PREFIX = "refresh:";

    private final StringRedisTemplate redisTemplate;
    private final Map<String, TokenEntry> inMemoryStore = new ConcurrentHashMap<>();

    @Value("${application.security.jwt.refresh-expiration:604800000}")
    private long refreshExpirationMs;

    public RefreshTokenService(@Autowired(required = false) StringRedisTemplate redisTemplate) {
        this.redisTemplate = redisTemplate;
        if (redisTemplate == null) {
            log.info("Redis not available: using in-memory refresh token store");
        }
    }

    /**
     * Creates a new refresh token for the user and stores it.
     */
    public String create(Long userId) {
        String token = UUID.randomUUID().toString().replace("-", "");
        long expiresAt = System.currentTimeMillis() + refreshExpirationMs;
        if (redisTemplate != null) {
            redisTemplate.opsForValue().set(KEY_PREFIX + token, userId.toString(), Duration.ofMillis(refreshExpirationMs));
        } else {
            inMemoryStore.put(token, new TokenEntry(userId, expiresAt));
        }
        return token;
    }

    /**
     * Validates the refresh token and returns the user id if valid, null otherwise.
     */
    public Long validateAndGetUserId(String refreshToken) {
        if (refreshToken == null || refreshToken.isBlank()) return null;
        if (redisTemplate != null) {
            String value = redisTemplate.opsForValue().get(KEY_PREFIX + refreshToken);
            if (value == null) return null;
            try {
                return Long.parseLong(value);
            } catch (NumberFormatException e) {
                return null;
            }
        }
        TokenEntry entry = inMemoryStore.get(refreshToken);
        if (entry == null || System.currentTimeMillis() > entry.expiresAt) return null;
        return entry.userId;
    }

    /**
     * Revokes the refresh token (e.g. on logout or after rotation).
     */
    public void revoke(String refreshToken) {
        if (refreshToken == null || refreshToken.isBlank()) return;
        if (redisTemplate != null) {
            redisTemplate.delete(KEY_PREFIX + refreshToken);
        } else {
            inMemoryStore.remove(refreshToken);
        }
    }

    private record TokenEntry(long userId, long expiresAt) {}

    /**
     * Validates, revokes the old token, and returns user id. Use for refresh rotation.
     */
    public Long consumeAndGetUserId(String refreshToken) {
        Long userId = validateAndGetUserId(refreshToken);
        if (userId == null) return null;
        revoke(refreshToken);
        return userId;
    }
}
