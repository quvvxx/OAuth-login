package com.example.OAuth_login.global.oauth;

import com.example.OAuth_login.domain.user.enums.Provider;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.validation.annotation.Validated;
import java.util.Map;

@Validated
@ConfigurationProperties(prefix = "oauth")
public record OAuthProperties(@NotEmpty Map<Provider, @Valid ProviderSettings> providers) {

    public ProviderSettings get(Provider provider) {
        ProviderSettings settings = providers.get(provider);
        if (settings == null) throw new IllegalArgumentException("지원하지 않는 제공자: " + provider);

        return settings;
    }

    public record ProviderSettings(
            @NotBlank String clientId,
            @NotBlank String clientSecret,
            @NotBlank String redirectUri,
            @NotBlank String authorizationUri, // 사용자 로그인 및 권한 동의 요청 주소
            @NotBlank String tokenUri,
            @NotBlank String userInfoUri,
            String scope
    ) {
    }
}
