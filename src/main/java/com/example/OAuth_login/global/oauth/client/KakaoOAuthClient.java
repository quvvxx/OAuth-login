package com.example.OAuth_login.global.oauth.client;

import com.example.OAuth_login.domain.user.enums.Provider;
import com.example.OAuth_login.global.oauth.OAuthProperties;
import com.example.OAuth_login.global.oauth.dto.OAuthTokenResponse;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Component;
import org.springframework.util.LinkedMultiValueMap;
import org.springframework.util.MultiValueMap;
import org.springframework.web.client.RestClient;

@Component
public class KakaoOAuthClient implements OAuthClient {

    private final OAuthProperties.ProviderSettings settings;
    private final RestClient restClient;

    public KakaoOAuthClient(OAuthProperties oAuthProperties, RestClient oAuthRestClient){
        this.settings = oAuthProperties.get(Provider.KAKAO);
        this.restClient = oAuthRestClient;
    }

    @Override
    public Provider provider() {
        return Provider.KAKAO;
    }

    @Override
    public String getUserId(String code, String codeVerifier) {
        String accessToken = requestAccessToken(code, codeVerifier);

        KakaoUserResponse user = restClient.get()
                .uri(settings.userInfoUri())
                .header(HttpHeaders.AUTHORIZATION, "Bearer "+ accessToken)
                .retrieve()
                .body(KakaoUserResponse.class);

        return String.valueOf(user.id());
    }

    private String requestAccessToken(String code, String codeVerifier){
        MultiValueMap<String, String> form = new LinkedMultiValueMap<>(); // 폼 형식으로 보내려면 MultiValueMap여야 함

        form.add("grant_type", "authorization_code");
        form.add("client_id", settings.clientId());
        form.add("client_secret", settings.clientSecret());
        form.add("redirect_uri", settings.redirectUri());
        form.add("code", code);
        form.add("code_verifier", codeVerifier);

        OAuthTokenResponse tokenResponse = restClient.post()
                .uri(settings.tokenUri())
                .contentType(MediaType.APPLICATION_FORM_URLENCODED)
                .body(form)
                .retrieve()
                .body(OAuthTokenResponse.class);

        return tokenResponse.accessToken();

    }

    private record KakaoUserResponse(Long id){ }
}
