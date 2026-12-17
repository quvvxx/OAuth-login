package com.example.OAuth_login.domain.user.repository;

import com.example.OAuth_login.domain.user.entity.SocialAccount;
import com.example.OAuth_login.domain.user.enums.Provider;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface SocialAccountRepository extends JpaRepository<SocialAccount, Long> {
    Optional<SocialAccount> findByProviderAndProviderUserId(Provider provider, String providerUserId);
}
