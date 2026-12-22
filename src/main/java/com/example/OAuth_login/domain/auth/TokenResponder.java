package com.example.OAuth_login.domain.auth;

import com.example.OAuth_login.domain.auth.dto.response.AccessTokenResponse;
import com.example.OAuth_login.domain.auth.dto.response.TokenResponse;
import com.example.OAuth_login.global.security.cookie.CookieManager;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpHeaders;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class TokenResponder {

    private final CookieManager cookieManager;

    public ResponseEntity<AccessTokenResponse> signup(TokenResponse tokens){
        HttpHeaders headers = new HttpHeaders();

        headers.add(HttpHeaders.SET_COOKIE, cookieManager.refreshToken(tokens.refreshToken()).toString());
        headers.add(HttpHeaders.SET_COOKIE, cookieManager.deleteSignupToken().toString());

        return ok(headers, tokens);
    }

    public ResponseEntity<AccessTokenResponse> reissue(TokenResponse tokens){
        HttpHeaders headers = new HttpHeaders();

        headers.add(HttpHeaders.SET_COOKIE, cookieManager.refreshToken(tokens.refreshToken()).toString());

        return ok(headers, tokens);
    }

    public ResponseEntity<Void> logout(){
        return ResponseEntity.noContent()
                .header(HttpHeaders.SET_COOKIE, cookieManager.deleteRefreshToken().toString())
                .build();
    }

    public ResponseEntity<AccessTokenResponse> ok(HttpHeaders headers, TokenResponse tokens){
        return ResponseEntity.ok()
                .headers(headers).body(new AccessTokenResponse(tokens.accessToken()));
    }
}
