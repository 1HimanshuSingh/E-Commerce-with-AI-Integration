package com.himanshu.ecommerce.user;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record RegisterRequest(
        @Email @NotBlank String email,
        @NotBlank @Size(min = 6) String password,
        String name) {}

record LoginRequest(@Email @NotBlank String email, @NotBlank String password) {}

record AuthResponse(String token, UserView user) {}

record UserView(String id, String email, String name, String role) {}