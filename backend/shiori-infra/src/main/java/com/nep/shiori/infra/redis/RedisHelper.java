package com.nep.shiori.infra.redis;

import java.time.Duration;
import java.util.Optional;

import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Component;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import tools.jackson.core.JacksonException;
import tools.jackson.core.type.TypeReference;
import tools.jackson.databind.json.JsonMapper;

@Slf4j
@Component
@RequiredArgsConstructor
public class RedisHelper {

    private final StringRedisTemplate stringRedisTemplate;
    private final JsonMapper jsonMapper;

    public void setString(String key, String value, Duration ttl) {
        stringRedisTemplate.opsForValue().set(key, value, ttl);
        log.debug("Redis 写入字符串成功: key={}, ttl={}", key, ttl);
    }

    public Optional<String> getString(String key) {
        return Optional.ofNullable(stringRedisTemplate.opsForValue().get(key));
    }

    public void setJson(String key, Object value, Duration ttl) {
        try {
            String json = jsonMapper.writeValueAsString(value);
            stringRedisTemplate.opsForValue().set(key, json, ttl);
            log.debug("Redis 写入 JSON 成功: key={}, ttl={}", key, ttl);
        } catch (JacksonException ex) {
            log.error("Redis JSON 序列化失败: key={}", key, ex);
            throw ex;
        }
    }

    public <T> Optional<T> getJson(String key, Class<T> type) {
        return getString(key).map(json -> {
            try {
                return jsonMapper.readValue(json, type);
            } catch (JacksonException ex) {
                log.error("Redis JSON 反序列化失败: key={}, targetType={}", key, type.getName(), ex);
                throw ex;
            }
        });
    }

    public <T> Optional<T> getJson(String key, TypeReference<T> typeRef) {
        return getString(key).map(json -> {
            try {
                return jsonMapper.readValue(json, typeRef);
            } catch (JacksonException ex) {
                log.error("Redis JSON 反序列化失败: key={}, targetType={}", key, typeRef.getType(), ex);
                throw ex;
            }
        });
    }

    public boolean delete(String key) {
        boolean deleted = Boolean.TRUE.equals(stringRedisTemplate.delete(key));
        log.debug("Redis 删除键: key={}, deleted={}", key, deleted);
        return deleted;
    }

    public boolean hasKey(String key) {
        return Boolean.TRUE.equals(stringRedisTemplate.hasKey(key));
    }

    public boolean expire(String key, Duration ttl) {
        boolean updated = Boolean.TRUE.equals(stringRedisTemplate.expire(key, ttl));
        log.debug("Redis 更新过期时间: key={}, ttl={}, updated={}", key, ttl, updated);
        return updated;
    }

    public Long increment(String key) {
        Long value = stringRedisTemplate.opsForValue().increment(key);
        log.debug("Redis 计数自增: key={}, value={}", key, value);
        return value;
    }
}
