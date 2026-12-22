package com.example.OAuth_login.domain.auth;

import com.example.OAuth_login.domain.auth.dto.OAuthLoginResult;
import com.example.OAuth_login.global.AppProperties;
import com.example.OAuth_login.global.response.RedirectResponse;
import com.example.OAuth_login.global.security.cookie.CookieManager;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseCookie;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Component;
import java.net.URI;

@Component
@RequiredArgsConstructor
public class OAuthLoginResponder {

    private final CookieManager cookieManager;
    private final AppProperties appProperties;

    public ResponseEntity<Void> respond(OAuthLoginResult result){
        if (result.isLoggedIn())
            return redirect("/login/success",
                    cookieManager.refreshToken(result.tokens().refreshToken()));

        return redirect("/signup",
                cookieManager.signupToken(result.signupToken()));

    }

    private ResponseEntity<Void> redirect(String path, ResponseCookie cookie){
        return RedirectResponse.to(
                URI.create(appProperties.frontUrl() + path),
                cookieManager.deleteOauthState(),
                cookieManager.deleteOauthVerifier(),
                cookie
        );
    }
}
