package com.example.OAuth_login.domain.auth.dto;

public record TokenResponse(
        String accessToken,
        String refreshToken
) {
}
