package org.javaboy.vhr.framework.security.limit;

import jakarta.servlet.http.HttpServletRequest;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.dao.DataAccessException;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.data.redis.core.script.DefaultRedisScript;
import org.springframework.stereotype.Service;

import java.util.Arrays;
import java.util.Collections;
import java.util.List;

/**
 * 登录失败次数限流：按 IP + 用户名在 Redis 中计数，超过阈值后拒绝登录。
 * key 为 vhr:login:fail:<ip>:<username>，第一次失败时设置窗口过期时间，窗口内累加。
 */
@Service
public class LoginAttemptService {

    private static final String KEY_PREFIX = "vhr:login:fail:";
    private static final String FORWARDED_HEADER = "X-Forwarded-For";

    private static final DefaultRedisScript<Long> RECORD_FAILURE_SCRIPT = new DefaultRedisScript<>(
            "local current = tonumber(redis.call('GET', KEYS[1]) or '0') "
                    + "if current >= tonumber(ARGV[2]) then return current end "
                    + "current = redis.call('INCR', KEYS[1]) "
                    + "if current == 1 then redis.call('EXPIRE', KEYS[1], ARGV[1]) end "
                    + "return current", Long.class);

    @Autowired
    private StringRedisTemplate redisTemplate;

    @Value("${vhr.login-limit.max-attempts:5}")
    private int maxAttempts;

    @Value("${vhr.login-limit.window-seconds:300}")
    private long windowSeconds;

    @Value("${vhr.login-limit.trust-forwarded-for:false}")
    private boolean trustForwardedFor;

    @Value("${vhr.login-limit.trusted-proxies:}")
    private String trustedProxies;

    /**
     * 只有请求来自可信代理时才采信 X-Forwarded-For，避免客户端直接伪造 IP。
     */
    public String resolveClientIp(HttpServletRequest request) {
        String remoteAddr = normalizeIp(request.getRemoteAddr());
        if (!trustForwardedFor || !isTrustedProxy(remoteAddr)) {
            return remoteAddr;
        }
        String forwarded = request.getHeader(FORWARDED_HEADER);
        if (forwarded == null || forwarded.isBlank()) {
            return remoteAddr;
        }
        String first = forwarded.split(",")[0].trim();
        return first.isEmpty() ? remoteAddr : normalizeIp(first);
    }

    /**
     * 记录一次失败，返回当前窗口内的失败次数。
     */
    public long recordFailure(LoginAttemptIdentity identity) {
        try {
            Long count = redisTemplate.execute(RECORD_FAILURE_SCRIPT,
                    Collections.singletonList(keyOf(identity)),
                    String.valueOf(windowSeconds), String.valueOf(maxAttempts));
            return count == null ? 0 : count;
        } catch (DataAccessException e) {
            return 0;
        }
    }

    /**
     * 是否已达到阈值。
     */
    public boolean isLocked(LoginAttemptIdentity identity) {
        try {
            return currentFailures(identity) >= maxAttempts;
        } catch (DataAccessException e) {
            return false;
        }
    }

    /**
     * 还剩几次尝试机会。
     */
    public long remainingAttempts(LoginAttemptIdentity identity) {
        try {
            return Math.max(0, maxAttempts - currentFailures(identity));
        } catch (DataAccessException e) {
            return maxAttempts;
        }
    }

    /**
     * 距离自动解锁还有多少秒。
     */
    public long remainingSeconds(LoginAttemptIdentity identity) {
        try {
            Long ttl = redisTemplate.getExpire(keyOf(identity));
            return ttl == null || ttl < 0 ? 0 : ttl;
        } catch (DataAccessException e) {
            return 0;
        }
    }

    /**
     * 登录成功后清除计数。
     */
    public void clear(LoginAttemptIdentity identity) {
        try {
            redisTemplate.delete(keyOf(identity));
        } catch (DataAccessException ignored) {
        }
    }

    private long currentFailures(LoginAttemptIdentity identity) {
        String value = redisTemplate.opsForValue().get(keyOf(identity));
        if (value == null) {
            return 0;
        }
        try {
            return Long.parseLong(value);
        } catch (NumberFormatException e) {
            return 0;
        }
    }

    private String keyOf(LoginAttemptIdentity identity) {
        String username = identity.username();
        String safeUsername = username == null || username.isBlank() ? "unknown" : username;
        return KEY_PREFIX + identity.clientIp() + ":" + safeUsername;
    }

    private boolean isTrustedProxy(String ip) {
        for (String proxy : trustedProxyList()) {
            if (proxy.contains("/")) {
                if (isInCidr(ip, proxy)) {
                    return true;
                }
            } else if (proxy.equalsIgnoreCase(ip)) {
                return true;
            }
        }
        return false;
    }

    private List<String> trustedProxyList() {
        if (trustedProxies == null || trustedProxies.isBlank()) {
            return List.of();
        }
        return Arrays.stream(trustedProxies.split(","))
                .map(String::trim)
                .filter(value -> !value.isEmpty())
                .toList();
    }

    private boolean isInCidr(String ip, String cidr) {
        String[] parts = cidr.split("/");
        if (parts.length != 2) {
            return false;
        }
        try {
            long address = ipv4ToLong(ip);
            long network = ipv4ToLong(parts[0]);
            int prefix = Integer.parseInt(parts[1]);
            if (address < 0 || network < 0 || prefix < 0 || prefix > 32) {
                return false;
            }
            long mask = prefix == 0 ? 0 : (0xFFFFFFFFL << (32 - prefix)) & 0xFFFFFFFFL;
            return (address & mask) == (network & mask);
        } catch (NumberFormatException e) {
            return false;
        }
    }

    private long ipv4ToLong(String ip) {
        String[] parts = ip.split("\\.");
        if (parts.length != 4) {
            return -1;
        }
        long value = 0;
        for (String part : parts) {
            int octet = Integer.parseInt(part);
            if (octet < 0 || octet > 255) {
                return -1;
            }
            value = (value << 8) | octet;
        }
        return value;
    }

    private String normalizeIp(String ip) {
        if (ip == null || ip.isBlank()) {
            return "";
        }
        String value = ip.trim();
        if (value.equalsIgnoreCase("0:0:0:0:0:0:0:1") || value.equalsIgnoreCase("::1")) {
            return "127.0.0.1";
        }
        if (value.toLowerCase().startsWith("::ffff:")) {
            return value.substring(7);
        }
        return value;
    }
}
