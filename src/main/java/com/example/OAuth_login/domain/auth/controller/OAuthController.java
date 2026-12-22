package com.example.OAuth_login.domain.auth.controller;

import com.example.OAuth_login.domain.auth.OAuthLoginResponder;
import com.example.OAuth_login.domain.auth.TokenResponder;
import com.example.OAuth_login.domain.auth.dto.OAuthCallback;
import com.example.OAuth_login.domain.auth.dto.OAuthLoginResult;
import com.example.OAuth_login.domain.auth.dto.request.AuthorizationRequest;
import com.example.OAuth_login.domain.auth.dto.request.SignupRequest;
import com.example.OAuth_login.domain.auth.dto.response.AccessTokenResponse;
import com.example.OAuth_login.domain.auth.dto.response.TokenResponse;
import com.example.OAuth_login.domain.auth.service.LogoutService;
import com.example.OAuth_login.domain.auth.service.OAuthAuthorizationService;
import com.example.OAuth_login.domain.auth.service.ReissueService;
import com.example.OAuth_login.domain.auth.service.SignupService;
import com.example.OAuth_login.domain.user.enums.Provider;
import com.example.OAuth_login.global.oauth.service.OAuthLoginService;
import com.example.OAuth_login.global.response.RedirectResponse;
import com.example.OAuth_login.global.security.cookie.CookieManager;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.CookieValue;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequiredArgsConstructor
public class OAuthController {

    private final OAuthAuthorizationService oAuthAuthorizationService;
    private final CookieManager cookieManager;
    private final OAuthLoginService oAuthLoginService;
    private final OAuthLoginResponder oAuthLoginResponder;
    private final SignupService signupService;
    private final ReissueService reissueService;
    private final LogoutService logoutService;
    private final TokenResponder tokenResponder;

    @GetMapping("/oauth2/authorization/{provider}")
    public ResponseEntity<Void> loginStart(@PathVariable Provider provider){
        AuthorizationRequest request =
                oAuthAuthorizationService.createAuthorizationRequest(provider);

        return RedirectResponse.to(
                request.loginUri(),
                cookieManager.oauthState(request.state()),
                cookieManager.oauthVerifier(request.codeVerifier())
        );
    }

    @GetMapping("/login/oauth2/code/{provider}")
    public ResponseEntity<Void> callback(
            @PathVariable Provider provider,
            @RequestParam(required = false) String code,
            @RequestParam(required = false) String state,
            @RequestParam(required = false) String error,
            @CookieValue(name = CookieManager.OAUTH_STATE, required = false) String savedState,
            @CookieValue(name = CookieManager.OAUTH_VERIFIER, required = false) String codeVerifier
    ){
        OAuthCallback callback = new OAuthCallback(savedState, state, error, code, codeVerifier);
        OAuthLoginResult result = oAuthLoginService.login(provider, callback);

        return oAuthLoginResponder.respond(result);
    }

    @PostMapping("/auth/signup")
    public ResponseEntity<AccessTokenResponse> signup(
            @CookieValue(name = CookieManager.SIGNUP_TOKEN, required = false) String signupToken,
            @Valid @RequestBody SignupRequest request
    ){
        TokenResponse tokens = signupService.signup(signupToken, request.nickName());

        return tokenResponder.signup(tokens);
    }

    @PostMapping("/auth/reissue")
    public ResponseEntity<AccessTokenResponse> reissue(
            @CookieValue(name = CookieManager.REFRESH_TOKEN, required = false) String refreshToken
    ){
        TokenResponse tokens = reissueService.reissue(refreshToken);

        return tokenResponder.reissue(tokens);
    }

    @PostMapping("/auth/logout")
    public ResponseEntity<Void> logout(
            @CookieValue(name = CookieManager.REFRESH_TOKEN, required = false) String refreshToken
    ){
        logoutService.logout(refreshToken);

        return tokenResponder.logout();
    }
}
