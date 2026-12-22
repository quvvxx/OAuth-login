package com.example.OAuth_login.domain.auth.dto.response;

public record TokenResponse(
        String accessToken,
        String refreshToken
) {
}
