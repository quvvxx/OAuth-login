package com.example.OAuth_login.global.exception;

import lombok.Getter;
import org.springframework.http.HttpStatus;

@Getter
public enum ErrorCode {

    OAUTH_EXPIRED(HttpStatus.FOUND, "OAUTH_EXPIRED", "로그인 시간이 만료되었습니다."),
    OAUTH_FAILED(HttpStatus.FOUND, "OAUTH_FAILED", "소셜 로그인에 실패했습니다."),
    OAUTH_CANCELLED(HttpStatus.FOUND, "OAUTH_CANCELLED", "로그인을 취소했습니다."),

    INVALID_NICKNAME(HttpStatus.BAD_REQUEST, "INVALID_NICKNAME", "사용할 수 없는 닉네임입니다."),
    SIGNUP_EXPIRED(HttpStatus.UNAUTHORIZED, "SIGNUP_EXPIRED", "회원가입 시간이 만료되었습니다."),
    DUPLICATE_NICKNAME(HttpStatus.CONFLICT, "DUPLICATE_NICKNAME", "이미 사용 중인 닉네임입니다."),
    INVALID_REFRESH_TOKEN(HttpStatus.UNAUTHORIZED, "INVALID_REFRESH_TOKEN", "유효하지 않은 리프레시 토큰입니다."),
    INVALID_INPUT(HttpStatus.BAD_REQUEST, "INVALID_INPUT", "잘못된 입력입니다."),

    INTERNAL_ERROR(HttpStatus.INTERNAL_SERVER_ERROR, "INTERNAL_ERROR", "서버 오류가 발생했습니다.");

    private final HttpStatus status;
    private final String code;
    private final String message;

    ErrorCode(HttpStatus status, String code, String message) {
        this.status = status;
        this.code = code;
        this.message = message;
    }
}
