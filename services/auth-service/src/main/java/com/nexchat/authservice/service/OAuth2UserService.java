package com.nexchat.authservice.service;

import com.nexchat.authservice.model.AuthProvider;
import com.nexchat.authservice.model.Role;
import com.nexchat.authservice.model.User;
import com.nexchat.authservice.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.security.oauth2.client.userinfo.DefaultOAuth2UserService;
import org.springframework.security.oauth2.client.userinfo.OAuth2UserRequest;
import org.springframework.security.oauth2.core.OAuth2AuthenticationException;
import org.springframework.security.oauth2.core.user.OAuth2User;
import org.springframework.stereotype.Service;

import java.util.Optional;

@Service
@RequiredArgsConstructor
public class OAuth2UserService extends DefaultOAuth2UserService {

    private final UserRepository userRepository;

    @Override
    public OAuth2User loadUser(OAuth2UserRequest userRequest) throws OAuth2AuthenticationException {
       OAuth2User user = super.loadUser(userRequest);

       String email = user.getAttribute("email");
       String googleId = user.getAttribute("sub");
       String displayName = user.getAttribute("name");
       String profileImageUrl = user.getAttribute("picture");

       // User Exist test
        User existUser = userRepository
                .findByGoogleId(googleId)
                .orElseGet(() ->
                        userRepository
                                .findByEmail(email)
                                .orElse(null)
                );

        if (existUser == null) {
             existUser = User.builder()
                    .email(email)
                    .displayName(displayName)
                    .profileImageUrl(profileImageUrl)
                    .googleId(googleId)
                    .provider(AuthProvider.GOOGLE)
                    .role(Role.USER)
                    .build();
        } else{
            if (existUser.getGoogleId() == null) {
                existUser.setGoogleId(googleId);
                existUser.setProvider(AuthProvider.GOOGLE);
            }
            existUser.setDisplayName(displayName);
            existUser.setProfileImageUrl(profileImageUrl);
        }
        userRepository.save(existUser);

        return user;
    }
}
