package com.example.OAuth_login.domain.auth.dto;

import com.example.OAuth_login.domain.auth.dto.response.TokenResponse;

public record OAuthLoginResult(TokenResponse tokens, String signupToken) {

    public static OAuthLoginResult loggedIn(TokenResponse tokens){
        return new OAuthLoginResult(tokens, null);
    }

    public static OAuthLoginResult signupRequired(String signupToken){
        return new OAuthLoginResult(null, signupToken);
    }

    public boolean isLoggedIn(){
        return tokens != null;
    }
}
