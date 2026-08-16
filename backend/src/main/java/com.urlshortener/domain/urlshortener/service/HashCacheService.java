package com.urlshortener.domain.urlshortener.service;

import java.time.Duration;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Service;

@Service
public class HashCacheService {

    private final StringRedisTemplate redisTemplate;

    HashCacheService(StringRedisTemplate redisTemplate) {
        this.redisTemplate = redisTemplate;
    }

    public String findHash(String hash) {
        String cacheValue = redisTemplate.opsForValue().get(hash);
        if (cacheValue != null) {
            redisTemplate.expire(hash, Duration.ofHours(3));
            return cacheValue;
        }

        return null;
    }

    public void create(String hash, String destinationUrl, Duration ttl) {
        redisTemplate.opsForValue().set(hash, destinationUrl, ttl);
    }

}
