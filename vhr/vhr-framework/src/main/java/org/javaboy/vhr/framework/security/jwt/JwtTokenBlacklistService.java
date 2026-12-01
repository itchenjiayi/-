package org.javaboy.vhr.framework.security.jwt;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.dao.DataAccessException;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Service;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.time.Duration;
import java.util.Date;
import java.util.HexFormat;

@Service
public class JwtTokenBlacklistService {

    private static final String KEY_PREFIX = "vhr:jwt:blacklist:";

    @Autowired
    private StringRedisTemplate redisTemplate;

    public void revoke(String token, Date expiration) {
        long ttl = expiration.getTime() - System.currentTimeMillis();
        if (token == null || token.isBlank() || ttl <= 0) {
            return;
        }
        try {
            redisTemplate.opsForValue().set(keyOf(token), "1", Duration.ofMillis(ttl));
        } catch (DataAccessException ignored) {
        }
    }

    public boolean isRevoked(String token) {
        if (token == null || token.isBlank()) {
            return false;
        }
        try {
            return Boolean.TRUE.equals(redisTemplate.hasKey(keyOf(token)));
        } catch (DataAccessException e) {
            return false;
        }
    }

    private String keyOf(String token) {
        try {
            byte[] digest = MessageDigest.getInstance("SHA-256").digest(token.getBytes(StandardCharsets.UTF_8));
            return KEY_PREFIX + HexFormat.of().formatHex(digest);
        } catch (NoSuchAlgorithmException e) {
            throw new IllegalStateException("SHA-256 unavailable", e);
        }
    }
}
