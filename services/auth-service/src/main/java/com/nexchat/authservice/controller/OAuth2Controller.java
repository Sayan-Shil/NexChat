package com.nexchat.authservice.controller;

import com.nexchat.authservice.dto.AuthResponse;
import com.nexchat.authservice.service.AuthService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.core.user.OAuth2User;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/auth/oauth2")
@RequiredArgsConstructor
public class OAuth2Controller {


    private final AuthService authService;


    @GetMapping("/me")
    public ResponseEntity<?> getCurrentUser(
            @AuthenticationPrincipal OAuth2User oauth2User) {

        if (oauth2User == null) {
            return ResponseEntity
                    .status(401)
                    .body("Not authenticated");
        }

        String email = oauth2User.getAttribute("email");
        String name = oauth2User.getAttribute("name");
        String picture = oauth2User.getAttribute("picture");
        String googleId = oauth2User.getAttribute("sub");

        AuthResponse response = authService.handleGoogleLogin(
                email,
                name,
                picture,
                googleId
        );

        return ResponseEntity.ok(response);
    }

    @GetMapping("/callback/google")
    public ResponseEntity<String> googleCallback() {
        return ResponseEntity.ok(
                "Processing Google login...");
    }

}
