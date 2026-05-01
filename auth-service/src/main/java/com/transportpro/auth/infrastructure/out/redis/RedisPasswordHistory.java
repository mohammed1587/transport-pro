package com.transportpro.auth.infrastructure.out.redis;

import com.transportpro.auth.domain.port.out.PasswordHistory;
import com.transportpro.auth.domain.valueobject.UserId;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.security.crypto.bcrypt.BCrypt;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.List;

@Component
public class RedisPasswordHistory implements PasswordHistory {

    private static final String PREFIX = "password:history:";
    private final RedisTemplate<String, Object> redisTemplate;

    public RedisPasswordHistory(RedisTemplate<String, Object> redisTemplate) {
        this.redisTemplate = redisTemplate;
    }

    @Override
    public void save(UserId userId, String hashedPassword) {
        var key = PREFIX + userId.asString();
        redisTemplate.opsForList().leftPush(key, hashedPassword);
        redisTemplate.opsForList().trim(key, 0, 9); // Garder 10 derniers
    }

    @Override
    public List<String> findRecentHashes(UserId userId, int limit) {
        var key = PREFIX + userId.asString();
        var result = redisTemplate.opsForList().range(key, 0, limit - 1);
        if (result == null) return List.of();
        return result.stream().map(Object::toString).toList();
    }

    @Override
    public boolean wasPasswordUsed(UserId userId, String plainPassword, int historySize) {
        return findRecentHashes(userId, historySize).stream()
                .anyMatch(hash -> BCrypt.checkpw(plainPassword, hash));
    }
}
