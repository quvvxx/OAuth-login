package com.example.OAuth_login.domain.auth.controller;

import com.example.OAuth_login.domain.auth.dto.AuthorizationRequest;
import com.example.OAuth_login.domain.auth.service.OAuthAuthorizationService;
import com.example.OAuth_login.domain.user.enums.Provider;
import com.example.OAuth_login.global.response.RedirectResponse;
import com.example.OAuth_login.global.security.cookie.OAuthCookieManager;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequiredArgsConstructor
public class OAuthController {

    private final OAuthAuthorizationService oAuthAuthorizationService;
    private final OAuthCookieManager oAuthCookieManager;

    @GetMapping("/oauth2/authorization/{provider}")
    public ResponseEntity<Void> loginStart(@PathVariable Provider provider){
        AuthorizationRequest request =
                oAuthAuthorizationService.createAuthorizationRequest(provider);

        return RedirectResponse.to(
                request.loginUri(),
                oAuthCookieManager.create(OAuthCookieManager.STATE, request.state()),
                oAuthCookieManager.create(OAuthCookieManager.VERIFIER, request.codeVerifier())
        );
    }
}
