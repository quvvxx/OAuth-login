package com.example.OAuth_login.domain.auth.service;

import com.example.OAuth_login.domain.auth.dto.response.TokenResponse;
import com.example.OAuth_login.domain.auth.redis.RefreshTokenStore;
import com.example.OAuth_login.global.security.jwt.JwtProvider;
import com.example.OAuth_login.global.security.random.RandomTokenGenerator;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class TokenIssueService {

    private final JwtProvider jwtProvider;
    private final RefreshTokenStore refreshTokenStore;
    private final RandomTokenGenerator randomTokenGenerator;

    public TokenResponse issue(Long userId){

        String accessToken = jwtProvider.generateAccessToken(userId);
        String refreshToken = randomTokenGenerator.generate();

        refreshTokenStore.save(refreshToken, userId);

        return new TokenResponse(accessToken, refreshToken);
    }
}
