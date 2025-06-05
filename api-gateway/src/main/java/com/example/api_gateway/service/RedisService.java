package com.example.api_gateway.service;

import com.example.api_gateway.entity.ApiRoute;
import lombok.RequiredArgsConstructor;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;

@Service
@RequiredArgsConstructor
public class RedisService {
    private static final String HASH_KEY = "ROUTES";
    private final RedisTemplate<String, Object> redisTemplate;

    public void cacheRoutes(List<ApiRoute> routes) {
        redisTemplate.opsForValue().set(HASH_KEY, routes);
    }

    @SuppressWarnings("unchecked")
    public List<ApiRoute> getCachedRoutes() {
        Object value = redisTemplate.opsForValue().get(HASH_KEY);
        return value != null ? (List<ApiRoute>) value : new ArrayList<>();
    }

    public void evictRoutes() {
        redisTemplate.delete(HASH_KEY);
    }

    public Boolean hasCache() {
        return redisTemplate.hasKey(HASH_KEY);
    }
}
