package com.nexchat.apigateway.filter;

import com.nexchat.apigateway.util.JwtUtils;
import org.springframework.cloud.gateway.filter.GatewayFilterChain;
import org.springframework.cloud.gateway.filter.GlobalFilter;
import org.springframework.core.Ordered;
import org.springframework.http.HttpStatus;
import org.springframework.http.HttpStatusCode;
import org.springframework.http.server.reactive.ServerHttpResponse;
import org.springframework.http.server.reactive.ServerHttpRequest;
import org.springframework.stereotype.Component;
import org.springframework.web.server.ServerWebExchange;
import reactor.core.publisher.Mono;

import java.util.List;

@Component
public class JwtAuthFilter implements GlobalFilter, Ordered {

    private final JwtUtils jwtUtil;

    public JwtAuthFilter(JwtUtils jwtUtil) {
        this.jwtUtil = jwtUtil;
    }

    // Public Endpoints
    private static final List<String> PUBLIC_ROUTES = List.of(
            "/api/auth/register",
            "/api/auth/login",
            "/api/auth/oauth2",
            "/api/auth/health",
            // ─────────────────────────────────────────
            // OAuth2 callback — Google redirects here
            // Must bypass JWT — no token in callback!
            // ─────────────────────────────────────────
            "/login/oauth2/code",
            "/oauth2/authorization"
    );




    @Override
    public Mono<Void> filter(ServerWebExchange exchange, GatewayFilterChain chain) {
        // Get Request
        ServerHttpRequest request = exchange.getRequest();
        // Get Path
        String path =  request.getPath().toString();

        //Check For Public Path
        if(isPublicPath(path)){
           return chain.filter(exchange);
        }

        // It is now sure - path is private
        // Extract header
        String authHeader = request.getHeaders().getFirst("Authorization");

        // Validation
        if(authHeader == null || !authHeader.startsWith("Bearer ")){
            return unauthorizedResponse(exchange,
                    "Missing or invalid Authorization header");
        }

        // Extraction of Token
        String token = authHeader.substring(7);


        if (!jwtUtil.isTokenValid(token)) {
                return unauthorizedResponse(exchange,
                        "Invalid or expired JWT token");
        }


        // Valid Token

        // Extract Claims
        String userId = jwtUtil.extractUserId(token);
        String role = jwtUtil.extractRole(token);

        // Mutate Request
        ServerHttpRequest modifiedRequest = request.mutate()
                .header("X-USER-ID", userId)
                .header("X-USER-ROLE", role!=null ? role : "").build();


        // pass New request
        return chain.filter(exchange.mutate().request(modifiedRequest).build());

    }

    private Mono<Void> unauthorizedResponse(ServerWebExchange exchange, String message) {
        // Fetch the error response
        ServerHttpResponse response = exchange.getResponse();

        // Mutate Response by adding headers
        response.setStatusCode(HttpStatus.UNAUTHORIZED);
        response.getHeaders().set("X-Auth-Error", message);
        return response.setComplete();

    }

    private boolean isPublicPath(String path) {
        return PUBLIC_ROUTES.stream().anyMatch(path::startsWith);
    }

    @Override
    public int getOrder() {
        return -100;
    }
}
