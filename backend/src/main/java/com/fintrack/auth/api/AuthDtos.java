package com.fintrack.auth.api;

import jakarta.validation.constraints.*;
import java.util.UUID;

public final class AuthDtos {
    private AuthDtos() {}
    public record RegisterRequest(@NotBlank @Email @Size(max = 320) String email,
                                   @NotBlank @Size(min = 12, max = 128) String password,
                                   @NotBlank @Size(max = 200) String fullName) {}
    public record LoginRequest(@NotBlank @Email String email, @NotBlank String password) {}
    public record UserResponse(UUID id, String email, String fullName) {}
    public record AuthResponse(String accessToken, long expiresIn, UserResponse user) {}
}
