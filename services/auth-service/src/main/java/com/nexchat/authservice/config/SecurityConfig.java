package com.nexchat.authservice.config;

import com.nexchat.authservice.service.OAuth2UserService;
import com.nexchat.authservice.service.AuthService;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.context.ApplicationContext;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.annotation.web.configurers.AbstractHttpConfigurer;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.oauth2.core.user.OAuth2User;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.web.filter.ForwardedHeaderFilter;

@Configuration
@EnableWebSecurity
public class SecurityConfig {

    private final OAuth2UserService oauth2UserService;
    private final ApplicationContext applicationContext;

    public SecurityConfig(
            OAuth2UserService oauth2UserService,
            ApplicationContext applicationContext) {
        this.oauth2UserService = oauth2UserService;
        this.applicationContext = applicationContext;
    }

    @Bean
    public SecurityFilterChain securityFilterChain(
            HttpSecurity http) throws Exception {

        http
                .csrf(AbstractHttpConfigurer::disable)

                .authorizeHttpRequests(auth -> auth
                        .requestMatchers(
                                "/auth/register",
                                "/auth/login",
                                "/auth/oauth2/**",
                                "/auth/health",
                                "/login/oauth2/**",
                                "/oauth2/**",
                                "/actuator/health",
                                "/actuator/info"
                        ).permitAll()
                        .anyRequest().authenticated()
                )

                .sessionManagement(session -> session
                        .sessionCreationPolicy(SessionCreationPolicy.IF_REQUIRED)
                )

                .oauth2Login(oauth2 -> oauth2

                        .userInfoEndpoint(userInfo ->
                                userInfo.userService(oauth2UserService)
                        )

                        .successHandler((request, response, authentication) -> {

                            AuthService authService =
                                    applicationContext.getBean(AuthService.class);

                            OAuth2User oauth2User =
                                    (OAuth2User) authentication.getPrincipal();

                            // Extract Google user data
                            String email = oauth2User.getAttribute("email");
                            String name = oauth2User.getAttribute("name");
                            String picture = oauth2User.getAttribute("picture");
                            String googleId = oauth2User.getAttribute("sub");

                            var authResponse =
                                    authService.handleGoogleLogin(email, name, picture, googleId);

                            response.setContentType("application/json");
                            response.setStatus(HttpServletResponse.SC_OK);

                            response.getWriter().write(
                                    "{"
                                            + "\"token\":\"" + authResponse.getToken() + "\","
                                            + "\"email\":\"" + authResponse.getEmail() + "\","
                                            + "\"displayName\":\"" + authResponse.getDisplayName() + "\","
                                            + "\"profileImageUrl\":\"" + authResponse.getProfileImageUrl() + "\""
                                            + "}"
                            );
                        })

                        .failureHandler((request, response, exception) -> {
                            response.setStatus(HttpServletResponse.SC_UNAUTHORIZED);
                            response.setContentType("application/json");

                            response.getWriter().write(
                                    "{\"error\":\"Google login failed: "
                                            + exception.getMessage() + "\"}"
                            );
                        })
                );

        return http.build();
    }

    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }

    @Bean
    public ForwardedHeaderFilter forwardedHeaderFilter() {
        return new ForwardedHeaderFilter();
    }
}