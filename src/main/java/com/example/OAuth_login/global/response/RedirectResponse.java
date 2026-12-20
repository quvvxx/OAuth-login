package com.example.OAuth_login.global.response;

import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseCookie;
import org.springframework.http.ResponseEntity;
import java.net.URI;

public final class RedirectResponse {
    private RedirectResponse() {}

    public static ResponseEntity<Void> to(URI location, ResponseCookie... cookies){
        HttpHeaders headers = new HttpHeaders();

        headers.setLocation(location);
        for (ResponseCookie cookie : cookies){
            headers.add(HttpHeaders.SET_COOKIE, cookie.toString());
        }

        return new ResponseEntity<>(headers, HttpStatus.FOUND);

    }
}
