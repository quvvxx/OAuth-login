package com.example.OAuth_login.global.oauth.service;

import com.example.OAuth_login.domain.auth.dto.OAuthCallback;
import com.example.OAuth_login.domain.auth.dto.OAuthLoginResult;
import com.example.OAuth_login.domain.auth.redis.SignupTokenStore;
import com.example.OAuth_login.domain.auth.service.TokenIssueService;
import com.example.OAuth_login.domain.user.entity.SocialAccount;
import com.example.OAuth_login.domain.user.enums.Provider;
import com.example.OAuth_login.domain.user.enums.SignupInfo;
import com.example.OAuth_login.domain.user.repository.SocialAccountRepository;
import com.example.OAuth_login.global.exception.BusinessException;
import com.example.OAuth_login.global.exception.ErrorCode;
import com.example.OAuth_login.global.oauth.client.OAuthClient;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestClientException;
import java.util.List;
import java.util.Optional;

@Slf4j
@Service
@RequiredArgsConstructor
public class OAuthLoginService {

    private final List<OAuthClient> clients;
    private final SocialAccountRepository socialAccountRepository;
    private final TokenIssueService tokenIssueService;
    private final SignupTokenStore signupTokenStore;

    private OAuthClient findClient(Provider provider){
        for(OAuthClient client : clients){
            if (client.provider() == provider) return client;
        }

        throw new IllegalStateException("클라이언트 없음: " + provider);
    }

    public OAuthLoginResult login(Provider provider, OAuthCallback oAuthCallback){
        if (oAuthCallback.error() != null)
            throw new BusinessException(ErrorCode.OAUTH_CANCELLED);

        if (oAuthCallback.savedState() == null || oAuthCallback.codeVerifier() == null
                || !oAuthCallback.savedState().equals(oAuthCallback.state()))
            throw new BusinessException(ErrorCode.OAUTH_EXPIRED);

        String providerUserId;

        try {
            providerUserId = findClient(provider)
                    .getUserId(oAuthCallback.savedCode(), oAuthCallback.codeVerifier());
        } catch (RestClientException e){
            log.warn("{} 로그인 실패: {}", provider, e.getMessage());
            throw new BusinessException(ErrorCode.OAUTH_FAILED);
        }

        Optional<SocialAccount> account =
                socialAccountRepository.findByProviderAndProviderUserId(provider, providerUserId);

        if (account.isPresent()) {
            Long userId = account.get().getUser().getId();
            return OAuthLoginResult.loggedIn(tokenIssueService.issue(userId));
        }

        String signupToken = signupTokenStore.save(new SignupInfo(provider, providerUserId));
        return OAuthLoginResult.signupRequired(signupToken);
    }
}
