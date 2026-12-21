package com.example.OAuth_login.global.exception;

import com.example.OAuth_login.global.AppProperties;
import com.example.OAuth_login.global.response.RedirectResponse;
import com.example.OAuth_login.global.security.cookie.OAuthCookieManager;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.method.annotation.HandlerMethodValidationException;
import org.springframework.web.method.annotation.MethodArgumentTypeMismatchException;
import org.springframework.web.util.UriComponentsBuilder;
import java.net.URI;
import java.util.Optional;

@Slf4j
@RestControllerAdvice
@RequiredArgsConstructor
public class GlobalExceptionHandler {

    private final AppProperties appProperties;
    private final OAuthCookieManager oAuthCookieManager;

    @ExceptionHandler(BusinessException.class)
    public ResponseEntity<?> handleBusinessException(BusinessException e) {
        ErrorCode errorCode = e.getErrorCode();

        return switch (errorCode) {
            case OAUTH_EXPIRED -> redirectToLogin("expired");
            case OAUTH_FAILED -> redirectToLogin("failed");
            case OAUTH_CANCELLED -> redirectToLogin(); // 사용자가 직접 취소한 경우라 안내 없이 이동
            default -> ResponseEntity.status(errorCode.getStatus()).body(ErrorResponse.of(errorCode));
        };
    }

    @ExceptionHandler({
            MethodArgumentNotValidException.class,
            HandlerMethodValidationException.class,
            MethodArgumentTypeMismatchException.class,
            HttpMessageNotReadableException.class
    })
    public ResponseEntity<ErrorResponse> handleInvalidInput(Exception e) {
        log.debug("잘못된 입력: {}", e.getMessage());
        return ResponseEntity.status(ErrorCode.INVALID_INPUT.getStatus())
                .body(ErrorResponse.of(ErrorCode.INVALID_INPUT));
    }

    @ExceptionHandler(Exception.class)
    public ResponseEntity<ErrorResponse> handleException(Exception e) {
        log.error("처리되지 않은 예외", e);

        return ResponseEntity.status(ErrorCode.INTERNAL_ERROR.getStatus())
                .body(ErrorResponse.of(ErrorCode.INTERNAL_ERROR));
    }

    private ResponseEntity<Void> redirectToLogin() {
        return redirectToLogin(null);
    }

    private ResponseEntity<Void> redirectToLogin(String error) {
        URI location = UriComponentsBuilder.fromUriString(appProperties.frontUrl())
                .path("/login")
                .queryParamIfPresent("error", Optional.ofNullable(error))
                .build()
                .toUri();

        return RedirectResponse.to(
                location,
                oAuthCookieManager.delete(OAuthCookieManager.STATE),
                oAuthCookieManager.delete(OAuthCookieManager.VERIFIER)
        );
    }
}
