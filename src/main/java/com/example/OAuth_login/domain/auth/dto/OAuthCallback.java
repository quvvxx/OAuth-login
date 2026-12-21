package com.example.OAuth_login.domain.auth.dto;

public record OAuthCallback(
        String savedState,
        String state,
        String error,
        String savedCode,
        String codeVerifier
) {
}
