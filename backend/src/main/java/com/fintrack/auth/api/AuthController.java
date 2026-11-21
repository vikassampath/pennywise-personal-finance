package com.fintrack.auth.api;

import com.fintrack.auth.api.AuthDtos.*;
import com.fintrack.auth.application.AuthService;
import com.fintrack.security.JwtProperties;
import jakarta.servlet.http.*;
import jakarta.validation.Valid;
import java.util.UUID;
import org.springframework.http.*;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.security.web.csrf.CookieCsrfTokenRepository;
import org.springframework.security.web.csrf.CsrfToken;
import org.springframework.security.web.csrf.CsrfTokenRepository;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/v1/auth")
public class AuthController {
    private final AuthService auth;
    private final JwtProperties properties;
    private final CsrfTokenRepository csrfTokens = CookieCsrfTokenRepository.withHttpOnlyFalse();
    public AuthController(AuthService auth, JwtProperties properties) { this.auth = auth; this.properties = properties; }

    @PostMapping("/register") public ResponseEntity<AuthResponse> register(@Valid @RequestBody RegisterRequest request, HttpServletResponse response) {
        return withCookie(auth.register(request), response);
    }
    @PostMapping("/login") public ResponseEntity<AuthResponse> login(@Valid @RequestBody LoginRequest request, HttpServletResponse response) {
        return withCookie(auth.login(request), response);
    }
    @PostMapping("/refresh") public ResponseEntity<AuthResponse> refresh(@CookieValue(name = "${app.security.refresh-cookie-name:refresh_token}", required = false) String token, HttpServletResponse response) {
        if (token == null) return ResponseEntity.status(HttpStatus.UNAUTHORIZED).build();
        return withCookie(auth.refresh(token), response);
    }
    @PostMapping("/logout") public ResponseEntity<Void> logout(@CookieValue(name = "${app.security.refresh-cookie-name:refresh_token}", required = false) String token, HttpServletResponse response) {
        auth.logout(token); clearCookie(response); return ResponseEntity.noContent().build();
    }
    @PostMapping("/logout-all") public ResponseEntity<Void> logoutAll(@AuthenticationPrincipal Jwt jwt, HttpServletResponse response) {
        auth.logoutAll(UUID.fromString(jwt.getSubject())); clearCookie(response); return ResponseEntity.noContent().build();
    }
    @GetMapping("/me") public UserResponse me(@AuthenticationPrincipal Jwt jwt) {
        return new UserResponse(UUID.fromString(jwt.getSubject()), jwt.getClaimAsString("email"), jwt.getClaimAsString("fullName"));
    }
    @GetMapping("/csrf") public ResponseEntity<Void> csrf(HttpServletRequest request, HttpServletResponse response) {
        CsrfToken token = csrfTokens.generateToken(request);
        csrfTokens.saveToken(token, request, response);
        return ResponseEntity.noContent().build();
    }

    private ResponseEntity<AuthResponse> withCookie(AuthService.Issued issued, HttpServletResponse response) {
        ResponseCookie cookie = ResponseCookie.from(properties.refreshCookieName(), issued.refreshToken()).httpOnly(true).secure(properties.secureCookies())
            .sameSite(properties.refreshCookieSameSite()).path("/api/v1/auth").maxAge(properties.refreshTokenTtl()).build();
        response.addHeader(HttpHeaders.SET_COOKIE, cookie.toString());
        return ResponseEntity.ok(issued.response());
    }
    private void clearCookie(HttpServletResponse response) {
        response.addHeader(HttpHeaders.SET_COOKIE, ResponseCookie.from(properties.refreshCookieName(), "").httpOnly(true)
            .secure(properties.secureCookies()).path("/api/v1/auth").maxAge(0).build().toString());
    }
}
