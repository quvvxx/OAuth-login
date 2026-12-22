package com.example.OAuth_login.domain.auth.dto.request;

import java.net.URI;

public record AuthorizationRequest(
        URI loginUri,
        String state,
        String codeVerifier
) {
}
