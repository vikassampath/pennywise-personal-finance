package com.fintrack.user.domain;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.Id;
import jakarta.persistence.PrePersist;
import jakarta.persistence.Table;
import java.time.Instant;
import java.util.UUID;

@Entity
@Table(name = "app_users")
public class AppUser {
    public enum Status { ACTIVE, DISABLED }
    @Id private UUID id;
    @Column(nullable = false, unique = true, length = 320) private String email;
    @Column(name = "password_hash", nullable = false, length = 255) private String passwordHash;
    @Column(name = "full_name", nullable = false, length = 200) private String fullName;
    @Enumerated(EnumType.STRING) @Column(nullable = false, length = 20) private Status status = Status.ACTIVE;
    @Column(name = "email_verified", nullable = false) private boolean emailVerified;
    @Column(name = "last_login_at") private Instant lastLoginAt;
    @Column(name = "created_at", nullable = false, updatable = false) private Instant createdAt;
    @Column(name = "updated_at", nullable = false) private Instant updatedAt;

    protected AppUser() {}
    public AppUser(String email, String passwordHash, String fullName) {
        this.id = UUID.randomUUID(); this.email = email; this.passwordHash = passwordHash; this.fullName = fullName;
    }
    @PrePersist void timestamps() { createdAt = Instant.now(); updatedAt = createdAt; }
    public UUID getId() { return id; }
    public String getEmail() { return email; }
    public String getPasswordHash() { return passwordHash; }
    public String getFullName() { return fullName; }
    public Status getStatus() { return status; }
    public Instant getLastLoginAt() { return lastLoginAt; }
    public void markLogin(Instant time) { lastLoginAt = time; }
}
