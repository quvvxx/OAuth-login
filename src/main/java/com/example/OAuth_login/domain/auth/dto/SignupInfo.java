package com.example.OAuth_login.domain.auth.dto;

import com.example.OAuth_login.domain.user.enums.Provider;

public record SignupInfo(Provider provider, String providerUserId) {
}
