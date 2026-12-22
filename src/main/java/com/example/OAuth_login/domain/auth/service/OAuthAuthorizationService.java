package com.example.OAuth_login.domain.auth.service;

import com.example.OAuth_login.domain.auth.dto.request.AuthorizationRequest;
import com.example.OAuth_login.domain.user.enums.Provider;
import com.example.OAuth_login.global.oauth.OAuthProperties;
import com.example.OAuth_login.global.security.hash.Sha256Hasher;
import com.example.OAuth_login.global.security.random.RandomTokenGenerator;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.web.util.UriComponentsBuilder;
import java.net.URI;
import java.util.Optional;

@Service
@RequiredArgsConstructor
public class OAuthAuthorizationService {

    private final OAuthProperties oAuthProperties;
    private final Sha256Hasher sha256Hasher;
    private final RandomTokenGenerator randomTokenGenerator;

    public AuthorizationRequest createAuthorizationRequest(Provider provider){
        OAuthProperties.ProviderSettings settings = oAuthProperties.get(provider);

        String state = randomTokenGenerator.generate();
        String codeVerifier = randomTokenGenerator.generate();
        String codeChallenge = sha256Hasher.hash(codeVerifier);

        URI loginUri = UriComponentsBuilder.fromUriString(settings.authorizationUri())
                .queryParam("client_id", settings.clientId())
                .queryParam("redirect_uri", settings.redirectUri())
                .queryParam("response_type", "code")
                .queryParamIfPresent("scope", Optional.ofNullable(settings.scope()).filter(s -> !s.isBlank()))
                .queryParam("state", state)
                .queryParam("code_challenge", codeChallenge)
                .queryParam("code_challenge_method", "S256")
                .build()
                .encode()
                .toUri();

        return new AuthorizationRequest(loginUri, state, codeVerifier);
    }
}
