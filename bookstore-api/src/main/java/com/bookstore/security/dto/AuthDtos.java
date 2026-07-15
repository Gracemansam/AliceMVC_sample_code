package com.bookstore.security.dto;

import com.bookstore.security.Role;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

import java.util.Set;

/** Request/response DTOs for the auth endpoints. */
public class AuthDtos {

    public record RegisterRequest(
            @NotBlank String username,
            @NotBlank String password,
            @NotNull Set<Role> roles) { }

    public record LoginRequest(
            @NotBlank String username,
            @NotBlank String password) { }

    public record AuthResponse(String token, String username, Set<Role> roles) { }
}
