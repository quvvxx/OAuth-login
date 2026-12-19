package com.example.OAuth_login.domain.auth.redis;

import com.example.OAuth_login.global.security.hash.Sha256Hasher;
import lombok.RequiredArgsConstructor;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Component;
import java.time.Duration;
import java.util.Optional;

@Component
@RequiredArgsConstructor
public class RefreshTokenStore {

    private final StringRedisTemplate redisTemplate;
    private final Sha256Hasher sha256Hasher;

    private static final String PREFIX = "refresh:";
    private static final Duration EXPIRATION = Duration.ofDays(14);

    private String key(String refreshToken){
        return PREFIX + sha256Hasher.hash(refreshToken);
    }

    public void save(String refreshToken, Long userId){
        redisTemplate.opsForValue().set(key(refreshToken), String.valueOf(userId), EXPIRATION);
    }

    public Optional<Long> consume(String refreshToken){
        String userId = redisTemplate.opsForValue().getAndDelete(key(refreshToken));
        return Optional.ofNullable(userId).map(Long::valueOf);
    }

    public void delete(String refreshToken){
        redisTemplate.delete(key(refreshToken));
    }

}
