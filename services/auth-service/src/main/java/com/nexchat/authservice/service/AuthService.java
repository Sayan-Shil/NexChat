package com.nexchat.authservice.service;

import com.nexchat.authservice.dto.AuthResponse;
import com.nexchat.authservice.dto.LoginRequest;
import com.nexchat.authservice.dto.RegisterRequest;

public interface AuthService {
    AuthResponse register(RegisterRequest request);
    AuthResponse login(LoginRequest request);
    AuthResponse handleGoogleLogin(
            String email,
            String name,
            String picture,
            String googleId
    );
}
