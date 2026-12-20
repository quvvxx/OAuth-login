package com.example.OAuth_login.domain.auth.dto;

import java.net.URI;

public record AuthorizationRequest(
        URI loginUri,
        String state,
        String codeVerifier
) {
}
