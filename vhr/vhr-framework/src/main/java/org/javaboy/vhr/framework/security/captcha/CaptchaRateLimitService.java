package org.javaboy.vhr.framework.security.captcha;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.dao.DataAccessException;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.data.redis.core.script.DefaultRedisScript;
import org.springframework.stereotype.Service;

import java.util.Collections;

@Service
public class CaptchaRateLimitService {

    private static final String KEY_PREFIX = "vhr:captcha:rate:";
    private static final DefaultRedisScript<Long> ALLOW_SCRIPT = new DefaultRedisScript<>(
            "local current = redis.call('INCR', KEYS[1]) "
                    + "if current == 1 then redis.call('EXPIRE', KEYS[1], ARGV[1]) end "
                    + "if current > tonumber(ARGV[2]) then return 0 end "
                    + "return 1", Long.class);

    @Autowired
    private StringRedisTemplate redisTemplate;

    @Value("${vhr.captcha.rate-limit-per-minute:60}")
    private int limit;

    @Value("${vhr.captcha.rate-limit-window-seconds:60}")
    private long windowSeconds;

    public void check(String clientIp) {
        String key = KEY_PREFIX + (clientIp == null || clientIp.isBlank() ? "unknown" : clientIp);
        try {
            Long allowed = redisTemplate.execute(ALLOW_SCRIPT, Collections.singletonList(key),
                    String.valueOf(windowSeconds), String.valueOf(limit));
            if (allowed != null && allowed == 0L) {
                throw new CaptchaException("验证码请求过于频繁，请稍后再试");
            }
        } catch (DataAccessException ignored) {
        }
    }
}
