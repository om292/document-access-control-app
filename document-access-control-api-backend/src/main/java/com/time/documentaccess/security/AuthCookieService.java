package com.time.documentaccess.security;

import java.time.Duration;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.ResponseCookie;
import org.springframework.stereotype.Service;
import jakarta.servlet.http.HttpServletResponse;

@Service
public class AuthCookieService {
    public static final String COOKIE_NAME = "accessToken";
    private final boolean secure;
    private final String sameSite;
    private final long expirationMs;
    public AuthCookieService(@Value("${app.cookie.secure}") boolean secure,
                             @Value("${app.cookie.same-site}") String sameSite,
                             JwtService jwtService) {
        this.secure=secure; this.sameSite=sameSite; this.expirationMs=jwtService.getExpirationMs();
    }
    public void set(HttpServletResponse response, String token) {
        response.addHeader("Set-Cookie", ResponseCookie.from(COOKIE_NAME, token).httpOnly(true).secure(secure)
                .sameSite(sameSite).path("/").maxAge(Duration.ofMillis(expirationMs)).build().toString());
    }
    public void clear(HttpServletResponse response) {
        response.addHeader("Set-Cookie", ResponseCookie.from(COOKIE_NAME, "").httpOnly(true).secure(secure)
                .sameSite(sameSite).path("/").maxAge(Duration.ZERO).build().toString());
    }
}
