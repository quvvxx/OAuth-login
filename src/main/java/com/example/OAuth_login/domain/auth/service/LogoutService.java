package com.example.OAuth_login.domain.auth.service;

import com.example.OAuth_login.domain.auth.redis.RefreshTokenStore;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class LogoutService {

    private final RefreshTokenStore refreshTokenStore;

    public void logout(String refreshToken){
        if (refreshToken == null) return;

        refreshTokenStore.delete(refreshToken);
    }
}
