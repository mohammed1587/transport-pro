package com.transportpro.auth.infrastructure.out.redis;

import com.transportpro.auth.domain.port.out.TokenBlacklist;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.stereotype.Component;
import java.time.Duration;

@Component
public class RedisTokenBlacklist implements TokenBlacklist {

    private static final String PREFIX = "blacklist:token:";
    private final RedisTemplate<String, Object> redisTemplate;

    public RedisTokenBlacklist(RedisTemplate<String, Object> redisTemplate) {
        this.redisTemplate = redisTemplate;
    }

    @Override
    public void blacklist(String token, long expirySeconds) {
        redisTemplate.opsForValue().set(PREFIX + token, "revoked", Duration.ofSeconds(expirySeconds));
    }

    @Override
    public boolean isBlacklisted(String token) {
        return Boolean.TRUE.equals(redisTemplate.hasKey(PREFIX + token));
    }
}
