package com.example.OAuth_login.global.security.cookie;

import org.springframework.http.ResponseCookie;
import org.springframework.stereotype.Component;
import java.time.Duration;

@Component
public class OAuthCookieManager {

    public static final String STATE = "oauth_state";
    public static final String VERIFIER = "oauth_verifier";

    private static final String PATH = "/login/oauth2/code";
    private static final Duration MAX_AGE = Duration.ofMinutes(10);

    public ResponseCookie create(String name, String value){
        return ResponseCookie.from(name, value)
                .httpOnly(true) // 자바스크립트로 읽을 수 없음
                .secure(true) // https로만 보낼 수 있음
                .sameSite("Lax")
                .path(PATH)
                .maxAge(MAX_AGE)
                .build();
    }

    public ResponseCookie delete(String name){
        return ResponseCookie.from(name, "")
                .httpOnly(true)
                .secure(true)
                .sameSite("Lax")
                .path(PATH)
                .maxAge(0)
                .build();
    }
}
