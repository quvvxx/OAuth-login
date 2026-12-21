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
public class GoogleOAuthClient implements OAuthClient {

    private final OAuthProperties.ProviderSettings settings;
    private final RestClient restClient;

    public GoogleOAuthClient(OAuthProperties oAuthProperties, RestClient oAuthRestClient){
        this.settings = oAuthProperties.get(Provider.GOOGLE);
        this.restClient = oAuthRestClient;
    }

    @Override
    public Provider provider() {
        return Provider.GOOGLE;
    }

    @Override
    public String getUserId(String code, String codeVerifier) {
        String accessToken = requestAccessToken(code, codeVerifier);

        GoogleUserResponse user = restClient.get()
                .uri(settings.userInfoUri())
                .header(HttpHeaders.AUTHORIZATION, "Bearer "+ accessToken)
                .retrieve()
                .body(GoogleUserResponse.class);

        return user.sub();
    }

    private String requestAccessToken(String code, String codeVerifier){
        MultiValueMap<String, String> form = new LinkedMultiValueMap<>();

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

    private record GoogleUserResponse(String sub){ }
}
