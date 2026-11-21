package com.fintrack.auth.domain;

import com.fintrack.user.domain.AppUser;
import jakarta.persistence.*;
import java.time.Instant;
import java.util.UUID;

@Entity
@Table(name = "refresh_tokens")
public class RefreshToken {
    @Id private UUID id;
    @ManyToOne(fetch = FetchType.LAZY, optional = false) @JoinColumn(name = "user_id") private AppUser user;
    @Column(name = "token_hash", nullable = false, unique = true, length = 64) private String tokenHash;
    @Column(name = "family_id", nullable = false) private UUID familyId;
    @Column(name = "expires_at", nullable = false) private Instant expiresAt;
    @Column(name = "revoked_at") private Instant revokedAt;
    @Column(name = "replaced_by_token_id") private UUID replacedByTokenId;
    @Column(name = "created_at", nullable = false, updatable = false) private Instant createdAt;
    @Column(name = "updated_at", nullable = false) private Instant updatedAt;
    protected RefreshToken() {}
    public RefreshToken(AppUser user, String hash, UUID familyId, Instant expiresAt) {
        id = UUID.randomUUID(); this.user = user; tokenHash = hash; this.familyId = familyId; this.expiresAt = expiresAt;
    }
    @PrePersist void timestamps() { createdAt = Instant.now(); updatedAt = createdAt; }
    public UUID getId() { return id; } public AppUser getUser() { return user; }
    public UUID getFamilyId() { return familyId; } public Instant getExpiresAt() { return expiresAt; }
    public Instant getRevokedAt() { return revokedAt; } public UUID getReplacedByTokenId() { return replacedByTokenId; }
    public boolean usable(Instant now) { return revokedAt == null && expiresAt.isAfter(now); }
    public void rotate(UUID replacement) { revokedAt = Instant.now(); replacedByTokenId = replacement; }
    public void revoke() { revokedAt = Instant.now(); }
}
