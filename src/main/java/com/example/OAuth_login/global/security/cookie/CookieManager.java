package com.example.OAuth_login.global.security.cookie;

import org.springframework.http.ResponseCookie;
import org.springframework.stereotype.Component;
import java.time.Duration;

@Component
public class CookieManager {

    public static final String OAUTH_STATE = "oauth_state";
    public static final String OAUTH_VERIFIER = "oauth_verifier";
    public static final String REFRESH_TOKEN = "refresh_token";
    public static final String SIGNUP_TOKEN = "signup_token";

    private static final String OAUTH_PATH = "/login/oauth2/code";
    private static final String REFRESH_PATH = "/auth";
    private static final String SIGNUP_PATH = "/auth/signup";

    private static final Duration OAUTH_MAX_AGE = Duration.ofMinutes(10);
    private static final Duration REFRESH_MAX_AGE = Duration.ofDays(14);
    private static final Duration SIGNUP_MAX_AGE = Duration.ofMinutes(10);

    public ResponseCookie oauthState(String value) {
        return create(OAUTH_STATE, value, OAUTH_PATH, OAUTH_MAX_AGE);
    }

    public ResponseCookie oauthVerifier(String value) {
        return create(OAUTH_VERIFIER, value, OAUTH_PATH, OAUTH_MAX_AGE);
    }

    public ResponseCookie refreshToken(String value) {
        return create(REFRESH_TOKEN, value, REFRESH_PATH, REFRESH_MAX_AGE);
    }

    public ResponseCookie signupToken(String value) {
        return create(SIGNUP_TOKEN, value, SIGNUP_PATH, SIGNUP_MAX_AGE);
    }

    public ResponseCookie deleteOauthState() {
        return delete(OAUTH_STATE, OAUTH_PATH);
    }

    public ResponseCookie deleteOauthVerifier() {
        return delete(OAUTH_VERIFIER, OAUTH_PATH);
    }

    public ResponseCookie deleteRefreshToken() {
        return delete(REFRESH_TOKEN, REFRESH_PATH);
    }

    public ResponseCookie deleteSignupToken() {
        return delete(SIGNUP_TOKEN, SIGNUP_PATH);
    }

    private ResponseCookie create(String name, String value, String path, Duration maxAge) {
        return ResponseCookie.from(name, value)
                .httpOnly(true) // 자바스크립트로 읽을 수 없음
                .secure(true) // https로만 보낼 수 있음
                .sameSite("Lax")
                .path(path)
                .maxAge(maxAge)
                .build();
    }

    private ResponseCookie delete(String name, String path) {
        return create(name, "", path, Duration.ZERO);
    }
}
