package com.example.OAuth_login.global.security.random;

import org.springframework.stereotype.Component;

import java.security.SecureRandom;
import java.util.Base64;

@Component
public class RandomTokenGenerator {

    private static final int TOKEN_BYTE_LENGTH = 32;

    private final SecureRandom secureRandom = new SecureRandom();

    public String generate() {
        byte[] bytes = new byte[TOKEN_BYTE_LENGTH];
        secureRandom.nextBytes(bytes);

        // withoutPadding() -> PKCE code_challenge를 만들 때 =을 붙이면 안 됨
        return Base64.getUrlEncoder().withoutPadding().encodeToString(bytes);
    }
}
