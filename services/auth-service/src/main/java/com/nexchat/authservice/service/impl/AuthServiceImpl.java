package com.nexchat.authservice.service.impl;

import com.nexchat.authservice.dto.AuthResponse;
import com.nexchat.authservice.dto.LoginRequest;
import com.nexchat.authservice.dto.RegisterRequest;
import com.nexchat.authservice.model.AuthProvider;
import com.nexchat.authservice.model.Role;
import com.nexchat.authservice.model.User;
import com.nexchat.authservice.repository.UserRepository;
import com.nexchat.authservice.service.AuthService;
import com.nexchat.authservice.util.JwtUtil;
import lombok.RequiredArgsConstructor;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class AuthServiceImpl implements AuthService {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtUtil jwtUtil;

    @Override
    public AuthResponse register(RegisterRequest request) {
        // Email Check
        if(userRepository.existsByEmail(request.getEmail())) {
            throw new RuntimeException(
                    "Email already registered: "
                            + request.getEmail());
        }

        User user = User.builder()
                .email(request.getEmail())
                .password(passwordEncoder.encode(request.getPassword()))
                .displayName(request.getDisplayName())
                .provider(AuthProvider.LOCAL)
                .role(Role.USER)
                .build();
        User savedUser = userRepository.save(user);
        return buildAuthResponse(savedUser);

    }

    @Override
    public AuthResponse login(LoginRequest request) {
        User user = userRepository
                .findByEmail(request.getEmail())
                .orElseThrow(() ->
                        new RuntimeException("User not found"));

        if (user.getProvider() != AuthProvider.LOCAL) {
            throw new RuntimeException(
                    "Please login with Google");
        }

        if (!passwordEncoder.matches(
                request.getPassword(),
                user.getPassword())) {
            throw new RuntimeException(
                    "Invalid password");
        }

        return buildAuthResponse(user);
    }

    @Override
    public AuthResponse handleGoogleLogin(
            String email,
            String name,
            String picture,
            String googleId) {

        User user = userRepository.findByEmail(email)
                .orElseGet(() -> {

                    User newUser = User.builder()
                            .email(email)
                            .password(passwordEncoder.encode("GOOGLE_USER"))
                            .displayName(name != null ? name : "NO_DISPLAY")
                            .googleId(googleId)
                            .profileImageUrl(picture)
                            .provider(AuthProvider.GOOGLE)
                            .role(Role.USER)
                            .build();

                    return userRepository.save(newUser);
                });

        return buildAuthResponse(user);
    }

    private AuthResponse buildAuthResponse(User user) {
        String token = jwtUtil.generateToken(user);

        return AuthResponse.builder()
                .token(token)
                .tokenType("Bearer")
                .userId(user.getId())
                .email(user.getEmail())
                .displayName(user.getDisplayName())
                .profileImageUrl(user.getProfileImageUrl())
                .role(user.getRole().name())
                .build();
    }
}
