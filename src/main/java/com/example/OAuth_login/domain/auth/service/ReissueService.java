package com.example.OAuth_login.domain.auth.service;

import com.example.OAuth_login.domain.auth.dto.response.TokenResponse;
import com.example.OAuth_login.domain.auth.redis.RefreshTokenStore;
import com.example.OAuth_login.global.exception.BusinessException;
import com.example.OAuth_login.global.exception.ErrorCode;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class ReissueService {

    private final RefreshTokenStore refreshTokenStore;
    private final TokenIssueService tokenIssueService;

    public TokenResponse reissue(String refreshToken){
        if (refreshToken == null) throw new BusinessException(ErrorCode.INVALID_REFRESH_TOKEN);

        Long userId = refreshTokenStore.consume(refreshToken)
                .orElseThrow(() -> new BusinessException(ErrorCode.INVALID_REFRESH_TOKEN));

        return tokenIssueService.issue(userId);
    }
}
