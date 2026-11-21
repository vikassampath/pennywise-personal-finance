package com.fintrack.security;

import java.time.Duration;
import org.springframework.boot.context.properties.ConfigurationProperties;

@ConfigurationProperties("app.security")
public record JwtProperties(Jwt jwt, Duration refreshTokenTtl, String refreshCookieName,
                            String allowedOrigin, boolean secureCookies, String refreshCookieSameSite) {
    public record Jwt(String issuer, String audience, Duration accessTokenTtl,
                      String privateKeyPath, String publicKeyPath) {}
}
