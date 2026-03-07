package com.nexchat.apigateway.filter;

import org.springframework.cloud.gateway.filter.GatewayFilterChain;
import org.springframework.cloud.gateway.filter.GlobalFilter;
import org.springframework.core.Ordered;
import org.springframework.http.server.reactive.ServerHttpRequest;
import org.springframework.http.server.reactive.ServerHttpResponse;
import org.springframework.stereotype.Component;
import org.springframework.web.server.ServerWebExchange;
import reactor.core.publisher.Mono;

@Component
public class LoggingFilter implements GlobalFilter, Ordered {

    @Override
    public Mono<Void> filter(ServerWebExchange exchange, GatewayFilterChain chain) {
        // Get the request
        ServerHttpRequest request = exchange.getRequest();

        // Record StartTime
        long startTime = System.currentTimeMillis();

        // Collect Info that used in JwtAuthFilter
        String method = request.getMethod().name();
        String path   = request.getPath().toString();
        String userId = request.getHeaders()
                .getFirst("X-USER-ID");

        // Log
        System.out.println(
                "┌─────────────────────────────────────────\n" +
                        "│ INCOMING REQUEST                        \n" +
                        "│ Method  : " + method                + "\n" +
                        "│ Path    : " + path                  + "\n" +
                        "│ UserId  : " + (userId != null
                        ? userId : "anonymous") + "\n" +
                        "└─────────────────────────────────────────"
        );

        return chain.filter(exchange)
                .then(Mono.fromRunnable(() -> {
                    ServerHttpResponse response = exchange.getResponse();
                    long duration = System.currentTimeMillis() - startTime;

                    System.out.println(
                            "┌─────────────────────────────────────────\n" +
                                    "│ OUTGOING RESPONSE                       \n" +
                                    "│ Method  : " + method               + "\n" +
                                    "│ Path    : " + path                 + "\n" +
                                    "│ Status  : " + response.getStatusCode() + "\n" +
                                    "│ Duration: " + duration + "ms"      + "\n" +
                                    "└─────────────────────────────────────────"
                    );
                }));

    }

    @Override
    public int getOrder() {
        return -99;
    }
}
