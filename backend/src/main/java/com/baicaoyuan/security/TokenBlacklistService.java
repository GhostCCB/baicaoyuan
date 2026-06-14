package com.baicaoyuan.security;

import org.springframework.data.redis.RedisConnectionFailureException;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.stereotype.Service;

import java.time.Instant;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.TimeUnit;

@Service
public class TokenBlacklistService {

    private static final String PREFIX = "auth:blacklist:";

    private final RedisTemplate<String, Object> redisTemplate;
    private final Map<String, Long> localBlacklist = new ConcurrentHashMap<>();

    public TokenBlacklistService(RedisTemplate<String, Object> redisTemplate) {
        this.redisTemplate = redisTemplate;
    }

    public void blacklist(String token, long ttlMillis) {
        if (token == null || token.isBlank() || ttlMillis <= 0) {
            return;
        }

        long expiresAt = Instant.now().toEpochMilli() + ttlMillis;
        localBlacklist.put(token, expiresAt);
        try {
            redisTemplate.opsForValue().set(key(token), "1", ttlMillis, TimeUnit.MILLISECONDS);
        } catch (RedisConnectionFailureException ignored) {
            // Demo mode can run without Redis; local blacklist still protects the current JVM.
        }
    }

    public boolean isBlacklisted(String token) {
        if (token == null || token.isBlank()) {
            return false;
        }

        Long localExpiresAt = localBlacklist.get(token);
        if (localExpiresAt != null) {
            if (localExpiresAt > Instant.now().toEpochMilli()) {
                return true;
            }
            localBlacklist.remove(token);
        }

        try {
            return Boolean.TRUE.equals(redisTemplate.hasKey(key(token)));
        } catch (RedisConnectionFailureException ignored) {
            return false;
        }
    }

    private String key(String token) {
        return PREFIX + token;
    }
}
