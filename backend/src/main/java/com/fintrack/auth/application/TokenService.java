package com.fintrack.auth.application;

import com.fintrack.security.JwtProperties;
import com.fintrack.user.domain.AppUser;
import java.time.Instant;
import java.util.List;
import org.springframework.security.oauth2.jose.jws.SignatureAlgorithm;
import org.springframework.security.oauth2.jwt.*;
import org.springframework.stereotype.Service;

@Service
public class TokenService {
    private final JwtEncoder encoder;
    private final JwtProperties properties;
    public TokenService(JwtEncoder encoder, JwtProperties properties) { this.encoder = encoder; this.properties = properties; }
    public String issue(AppUser user) {
        Instant now = Instant.now();
        JwtClaimsSet claims = JwtClaimsSet.builder().issuer(properties.jwt().issuer()).audience(List.of(properties.jwt().audience()))
            .issuedAt(now).expiresAt(now.plus(properties.jwt().accessTokenTtl())).subject(user.getId().toString())
            .claim("email", user.getEmail()).claim("fullName", user.getFullName()).claim("roles", List.of("USER")).build();
        return encoder.encode(JwtEncoderParameters.from(JwsHeader.with(SignatureAlgorithm.RS256).build(), claims)).getTokenValue();
    }
}
