package org.javaboy.vhr.framework.service.cache;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.javaboy.vhr.framework.entity.RespBean;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.dao.DataAccessException;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.data.redis.core.script.DefaultRedisScript;
import org.springframework.stereotype.Service;

import java.time.Duration;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import java.util.UUID;
import java.util.concurrent.ThreadLocalRandom;
import java.util.function.Supplier;

/**
 * 字典/下拉列表缓存：读多写少的小数据优先从 Redis 取，未命中再查库并回填。
 * CRUD 写操作后调用 evict 主动失效；整库恢复/初始化后调用 evictAll 清空全部字典 key。
 * Redis 不可用时降级为直接查库，不影响接口可用性。
 */
@Service
public class DictionaryCacheService {

    public static final String KEY_NATIONS = "vhr:dict:nations";
    public static final String KEY_POLITICSSTATUS = "vhr:dict:politicsstatus";
    public static final String KEY_DEPARTMENTS = "vhr:dict:departments";
    public static final String KEY_JOBLEVELS = "vhr:dict:joblevels";
    public static final String KEY_POSITIONS = "vhr:dict:positions";
    public static final String KEY_ROLES = "vhr:dict:roles";

    private static final List<String> DICTIONARY_KEYS = List.of(
            KEY_NATIONS, KEY_POLITICSSTATUS, KEY_DEPARTMENTS,
            KEY_JOBLEVELS, KEY_POSITIONS, KEY_ROLES);

    private static final String NULL_SENTINEL = "__VHR_NULL__";
    private static final String LOCK_PREFIX = "vhr:lock:dict:";
    private static final DefaultRedisScript<Long> UNLOCK_SCRIPT = new DefaultRedisScript<>(
            "if redis.call('GET', KEYS[1]) == ARGV[1] then return redis.call('DEL', KEYS[1]) else return 0 end",
            Long.class);

    @Autowired
    private StringRedisTemplate redisTemplate;

    @Autowired
    private ObjectMapper objectMapper;

    @Value("${vhr.dict-cache.ttl-seconds:600}")
    private long ttlSeconds;

    @Value("${vhr.dict-cache.ttl-jitter-seconds:120}")
    private long ttlJitterSeconds;

    @Value("${vhr.dict-cache.null-ttl-seconds:30}")
    private long nullTtlSeconds;

    @Value("${vhr.dict-cache.lock-ttl-seconds:5}")
    private long lockTtlSeconds;

    @Value("${vhr.dict-cache.lock-wait-millis:50}")
    private long lockWaitMillis;

    @Value("${vhr.dict-cache.lock-wait-attempts:40}")
    private int lockWaitAttempts;

    public <T> T get(String key, Class<T> type, Supplier<T> loader) {
        try {
            String json = redisTemplate.opsForValue().get(key);
            if (json != null) {
                if (NULL_SENTINEL.equals(json)) {
                    return null;
                }
                try {
                    return objectMapper.readValue(json, type);
                } catch (JsonProcessingException e) {
                    redisTemplate.delete(key);
                }
            }
            return loadWithLock(key, type, loader);
        } catch (DataAccessException e) {
            return loader.get();
        }
    }

    private <T> T loadWithLock(String key, Class<T> type, Supplier<T> loader) {
        String lockKey = LOCK_PREFIX + key;
        String lockValue = UUID.randomUUID().toString();
        boolean locked = false;
        try {
            locked = Boolean.TRUE.equals(redisTemplate.opsForValue()
                    .setIfAbsent(lockKey, lockValue, Duration.ofSeconds(lockTtlSeconds)));
            if (locked) {
                return loadAndCache(key, type, loader);
            }
            for (int i = 0; i < lockWaitAttempts; i++) {
                Thread.sleep(lockWaitMillis);
                String json = redisTemplate.opsForValue().get(key);
                if (json != null) {
                    if (NULL_SENTINEL.equals(json)) {
                        return null;
                    }
                    try {
                        return objectMapper.readValue(json, type);
                    } catch (JsonProcessingException e) {
                        redisTemplate.delete(key);
                        break;
                    }
                }
            }
            return loader.get();
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            return loader.get();
        } finally {
            if (locked) {
                try {
                    redisTemplate.execute(UNLOCK_SCRIPT, Collections.singletonList(lockKey), lockValue);
                } catch (DataAccessException ignored) {
                }
            }
        }
    }

    private <T> T loadAndCache(String key, Class<T> type, Supplier<T> loader) {
        T data = loader.get();
        if (data instanceof RespBean bean && !Integer.valueOf(200).equals(bean.getStatus())) {
            return data;
        }
        try {
            String json = data == null ? NULL_SENTINEL : objectMapper.writeValueAsString(data);
            long ttl = data == null ? nullTtlSeconds : randomTtlSeconds();
            redisTemplate.opsForValue().set(key, json, Duration.ofSeconds(ttl));
        } catch (JsonProcessingException | DataAccessException ignored) {
        }
        return data;
    }

    private long randomTtlSeconds() {
        if (ttlJitterSeconds <= 0) {
            return ttlSeconds;
        }
        return ttlSeconds + ThreadLocalRandom.current().nextLong(0, ttlJitterSeconds + 1);
    }

    /**
     * 删除一个或多个缓存 key。
     */
    public void evict(String... keys) {
        if (keys != null && keys.length > 0) {
            try {
                redisTemplate.delete(Arrays.asList(keys));
            } catch (DataAccessException ignored) {
                // Redis 不可用时无需失效，TTL 到期后自然更新
            }
        }
    }

    /**
     * 清空全部字典缓存，用于整库恢复或初始化之后。字典 key 数量固定，直接删除固定集合。
     */
    public void evictAll() {
        try {
            redisTemplate.delete(DICTIONARY_KEYS);
        } catch (DataAccessException ignored) {
            // Redis 不可用时无需失效
        }
    }
}
