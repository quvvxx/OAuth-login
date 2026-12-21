package com.example.OAuth_login.global.oauth.client;

import com.example.OAuth_login.domain.user.enums.Provider;

public interface OAuthClient {

    Provider provider();

    String getUserId(String code, String codeVerifier);
}
