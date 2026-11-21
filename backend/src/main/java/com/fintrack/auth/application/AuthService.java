package com.fintrack.auth.application;

import com.fintrack.auth.api.AuthDtos.*;
import com.fintrack.auth.domain.RefreshToken;
import com.fintrack.auth.infrastructure.RefreshTokenRepository;
import com.fintrack.security.JwtProperties;
import com.fintrack.category.application.CategoryService;
import com.fintrack.user.domain.AppUser;
import com.fintrack.user.infrastructure.AppUserRepository;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.time.Instant;
import java.util.*;
import java.security.SecureRandom;
import org.springframework.http.HttpStatus;
import org.springframework.security.authentication.*;
import org.springframework.security.core.AuthenticationException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

@Service
public class AuthService {
    public record Issued(AuthResponse response, String refreshToken) {}
    private final AppUserRepository users;
    private final RefreshTokenRepository refreshTokens;
    private final PasswordEncoder passwordEncoder;
    private final AuthenticationManager authenticationManager;
    private final TokenService tokenService;
    private final JwtProperties properties;
    private final CategoryService categories;

    public AuthService(AppUserRepository users, RefreshTokenRepository refreshTokens, PasswordEncoder passwordEncoder,
                       AuthenticationManager authenticationManager, TokenService tokenService, JwtProperties properties,
                       CategoryService categories) {
        this.users = users; this.refreshTokens = refreshTokens; this.passwordEncoder = passwordEncoder;
        this.authenticationManager = authenticationManager; this.tokenService = tokenService; this.properties = properties;
        this.categories = categories;
    }

    @Transactional
    public Issued register(RegisterRequest request) {
        String email = request.email().trim().toLowerCase(Locale.ROOT);
        if (users.existsByEmailIgnoreCase(email)) throw new ResponseStatusException(HttpStatus.CONFLICT, "Unable to create account");
        AppUser user = users.save(new AppUser(email, passwordEncoder.encode(request.password()), request.fullName().trim()));
        categories.seedDefaults(user);
        return issue(user, UUID.randomUUID());
    }

    @Transactional
    public Issued login(LoginRequest request) {
        String email = request.email().trim().toLowerCase(Locale.ROOT);
        try { authenticationManager.authenticate(new UsernamePasswordAuthenticationToken(email, request.password())); }
        catch (AuthenticationException exception) { throw new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Invalid credentials"); }
        AppUser user = users.findByEmailIgnoreCase(email).orElseThrow(() -> new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Invalid credentials"));
        user.markLogin(Instant.now());
        return issue(user, UUID.randomUUID());
    }

    @Transactional
    public Issued refresh(String rawToken) {
        RefreshToken current = refreshTokens.findForUpdate(hash(rawToken))
            .orElseThrow(() -> new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Invalid refresh token"));
        if (!current.usable(Instant.now())) {
            refreshTokens.revokeFamily(current.getFamilyId());
            throw new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Invalid refresh token");
        }
        Issued next = issue(current.getUser(), current.getFamilyId());
        RefreshToken replacement = refreshTokens.findForUpdate(hash(next.refreshToken())).orElseThrow();
        current.rotate(replacement.getId());
        return next;
    }

    @Transactional
    public void logout(String rawToken) {
        if (rawToken != null) {
            refreshTokens.findForUpdate(hash(rawToken))
                .ifPresent(token -> refreshTokens.revokeFamily(token.getFamilyId()));
        }
    }
    @Transactional public void logoutAll(UUID userId) { refreshTokens.revokeAllForUser(userId); }

    private Issued issue(AppUser user, UUID family) {
        String raw = randomToken();
        refreshTokens.save(new RefreshToken(user, hash(raw), family, Instant.now().plus(properties.refreshTokenTtl())));
        return new Issued(new AuthResponse(tokenService.issue(user), properties.jwt().accessTokenTtl().toSeconds(),
            new UserResponse(user.getId(), user.getEmail(), user.getFullName())), raw);
    }
    private static String randomToken() {
        byte[] bytes = new byte[64];
        new SecureRandom().nextBytes(bytes);
        return Base64.getUrlEncoder().withoutPadding().encodeToString(bytes);
    }
    private static String hash(String value) {
        try { return HexFormat.of().formatHex(MessageDigest.getInstance("SHA-256").digest(value.getBytes(StandardCharsets.UTF_8))); }
        catch (Exception exception) { throw new IllegalStateException("Hashing unavailable", exception); }
    }
}
