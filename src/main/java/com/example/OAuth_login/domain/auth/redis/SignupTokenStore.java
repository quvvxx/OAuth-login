package com.example.OAuth_login.domain.auth.redis;

import com.example.OAuth_login.domain.user.enums.Provider;
import com.example.OAuth_login.domain.user.enums.SignupInfo;
import com.example.OAuth_login.global.security.hash.Sha256Hasher;
import com.example.OAuth_login.global.security.random.RandomTokenGenerator;
import lombok.RequiredArgsConstructor;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Component;
import java.time.Duration;
import java.util.Optional;

@Component
@RequiredArgsConstructor
public class SignupTokenStore {

    private static final String PREFIX = "signup:";
    private static final String SEPARATOR = ":";
    private static final Duration EXPIRATION = Duration.ofMinutes(10);

    private final StringRedisTemplate redisTemplate;
    private final RandomTokenGenerator randomTokenGenerator;
    private final Sha256Hasher sha256Hasher;

    private String key(String signupToken){
        return PREFIX + sha256Hasher.hash(signupToken);
    }

    public String save(SignupInfo signupInfo){
        String signupToken = randomTokenGenerator.generate();
        String value = signupInfo.provider() + SEPARATOR + signupInfo.providerUserId();

        redisTemplate.opsForValue().set(key(signupToken), value, EXPIRATION);
        return signupToken;
    }

    public Optional<SignupInfo> find(String signupToken){
        String value = redisTemplate.opsForValue().get(key(signupToken));
        if (value == null) return Optional.empty();

        String[] parts = value.split(SEPARATOR, 2);
        return Optional.of(new SignupInfo(Provider.valueOf(parts[0]), parts[1]));
    }

    public void delete(String signupToken){
        redisTemplate.delete(key(signupToken));
    }
}
