package com.example.OAuth_login.domain.auth.service;

import com.example.OAuth_login.domain.auth.dto.response.TokenResponse;
import com.example.OAuth_login.domain.auth.redis.SignupTokenStore;
import com.example.OAuth_login.domain.user.entity.SocialAccount;
import com.example.OAuth_login.domain.user.entity.User;
import com.example.OAuth_login.domain.auth.dto.SignupInfo;
import com.example.OAuth_login.domain.user.repository.SocialAccountRepository;
import com.example.OAuth_login.domain.user.repository.UserRepository;
import com.example.OAuth_login.global.exception.BusinessException;
import com.example.OAuth_login.global.exception.ErrorCode;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.stereotype.Service;

@Service
@Transactional
@RequiredArgsConstructor
public class SignupService {

    private final UserRepository userRepository;
    private final SocialAccountRepository socialAccountRepository;
    private final SignupTokenStore signupTokenStore;
    private final TokenIssueService tokenIssueService;

    public TokenResponse signup(String signupToken, String nickname){
        if (signupToken == null) throw new BusinessException(ErrorCode.SIGNUP_EXPIRED);

        SignupInfo info = signupTokenStore.find(signupToken)
                .orElseThrow(() -> new BusinessException(ErrorCode.SIGNUP_EXPIRED));

        String trimmed = nickname.strip();
        if (userRepository.existsByNickname(trimmed))
            throw new BusinessException(ErrorCode.DUPLICATE_NICKNAME);

        User user;

        try {
            user = userRepository.saveAndFlush(new User(trimmed));
        } catch (DataIntegrityViolationException e) {
            throw new BusinessException(ErrorCode.DUPLICATE_NICKNAME);
        }

        socialAccountRepository.save(new SocialAccount(user, info.provider(), info.providerUserId()));

        signupTokenStore.delete(signupToken);
        return tokenIssueService.issue(user.getId());
    }
}
