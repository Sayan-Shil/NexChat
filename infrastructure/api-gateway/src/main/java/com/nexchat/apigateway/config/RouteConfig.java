package com.nexchat.apigateway.config;

import org.springframework.cloud.gateway.route.RouteLocator;
import org.springframework.cloud.gateway.route.builder.RouteLocatorBuilder;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class RouteConfig {

    @Bean
    public RouteLocator customRouteLocator(RouteLocatorBuilder builder) {
        return builder.routes()
                .route("oauth2-callback-route", r -> r
                        .path("/login/oauth2/code/**",
                                "/oauth2/authorization/**")
                        .filters(f -> f
                                .stripPrefix(0)
                                // ─────────────────────────────
                                // Tell auth-service the REAL
                                // external host and port
                                // So OAuth2 redirect URI uses
                                // localhost:8080 not Docker IP
                                // ─────────────────────────────
                                .addRequestHeader(
                                        "X-Forwarded-Host",
                                        "localhost:8080")
                                .addRequestHeader(
                                        "X-Forwarded-Proto",
                                        "http")
                                .addRequestHeader(
                                        "X-Forwarded-Port",
                                        "8080")
                        )
                        .uri("lb://auth-service")
                )
                .route("auth-service-route",r-> r
                        .path("/api/auth/**")
                        .filters(f-> f
                                .stripPrefix(1)
                                .addRequestHeader("X-Gateway-Source", "nexchat-gateway")
                                .addRequestHeader("X-Forwarded-Host", "localhost:8080")
                                .addRequestHeader("X-Forwarded-Proto", "http")
                                .addRequestHeader("X-Forwarded-Port", "8080"))
                        .uri("lb://auth-service")
                )
                .route("chat-service-route",r-> r
                        .path("/api/chat/**")
                        .filters(f-> f
                                .stripPrefix(1)
                                .addRequestHeader("X-GATEWAY-SOURCE","nexchat-gateway"))
                        .uri("lb://chat-service")
                )

                .route("chat-websocket-route",r-> r
                        .path("/ws/**")
                        .filters(f-> f
                                .stripPrefix(0))
                        .uri("lb://chat-service")
                )
                .route("notification-service-route",r-> r
                        .path("/api/notification/**")
                        .filters(f-> f
                                .stripPrefix(1)
                                .addRequestHeader("X-GATEWAY-SOURCE","nexchat-gateway"))
                        .uri("lb://notification-service")
                )
                .route("presence-service-route",r-> r
                        .path("/api/presence/**")
                        .filters(f-> f
                                .stripPrefix(1)
                                .addRequestHeader("X-GATEWAY-SOURCE","nexchat-gateway"))
                        .uri("lb://presence-service")
                )
                .route("message-history-route",r-> r
                        .path("/api/history/**")
                        .filters(f-> f
                                .stripPrefix(1)
                                .addRequestHeader("X-GATEWAY-SOURCE","nexchat-gateway"))
                        .uri("lb://message-history-service")
                )
                .build();
    }
}
