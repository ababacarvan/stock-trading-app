
package com.stock.apigateway.filter;

import com.stock.apigateway.service.JwtService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

import org.springframework.cloud.gateway.filter.GatewayFilterChain;
import org.springframework.cloud.gateway.filter.GlobalFilter;
import org.springframework.core.Ordered;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpMethod;
import org.springframework.http.HttpStatus;
import org.springframework.http.server.reactive.ServerHttpRequest;
import org.springframework.stereotype.Component;
import org.springframework.web.server.ServerWebExchange;

import reactor.core.publisher.Mono;

@Component
@Slf4j
@RequiredArgsConstructor
public class JwtAuthGlobalFilter implements GlobalFilter, Ordered {

    private final JwtService jwtService;

    @Override
    public Mono<Void> filter(
            ServerWebExchange exchange,
            GatewayFilterChain chain) {

        ServerHttpRequest request = exchange.getRequest();

        String path = request.getURI().getPath();
        HttpMethod method = request.getMethod();

        // 1. Autoriser les requêtes OPTIONS (CORS)
        if (HttpMethod.OPTIONS.equals(method)) {
            return chain.filter(exchange);
        }

        // 2. Autoriser uniquement les endpoints publics
        if (isPublicEndpoint(path)) {
            log.debug("Public endpoint: {}", path);
            return chain.filter(exchange);
        }

        // 3. Récupérer Authorization
        String authHeader = request.getHeaders()
                .getFirst(HttpHeaders.AUTHORIZATION);

        if (authHeader == null || !authHeader.startsWith("Bearer ")) {
            log.warn("Missing or invalid Authorization header");
            return unauthorized(exchange);
        }

        // 4. Extraire le JWT
        String token = authHeader.substring(7).trim();

        if (token.isEmpty()) {
            return unauthorized(exchange);
        }

        // 5. Vérifier le JWT
        if (!jwtService.isTokenValid(token)) {
            log.warn("Invalid or expired JWT");
            return unauthorized(exchange);
        }

        // 6. Extraire le userId
        String userId;

        try {
            userId = jwtService.extractUserId(token);
        } catch (Exception e) {
            log.warn("Unable to extract userId from JWT");
            return unauthorized(exchange);
        }

        if (userId == null || userId.isBlank()) {
            return unauthorized(exchange);
        }

        log.debug("Authenticated user ID: {}", userId);

        // 7. Supprimer les headers d'identité fournis par le client
        // et ajouter le userId provenant du JWT vérifié.
        ServerHttpRequest modifiedRequest = request.mutate()
                .headers(headers -> {
                    headers.remove("X-User-Id");
                    headers.remove("X-Authenticated-User");
                    headers.remove("X-Authenticated-Email");

                    headers.add("X-User-Id", userId);
                })
                .build();

        // 8. Continuer vers le microservice
        return chain.filter(
                exchange.mutate()
                        .request(modifiedRequest)
                        .build()
        );
    }

    private boolean isPublicEndpoint(String path) {

        return path.contains("/login")
                || path.contains("/ws")
                || path.contains("/register")
                || path.contains("/actuator/health");
    }

    private Mono<Void> unauthorized(ServerWebExchange exchange) {

        exchange.getResponse()
                .setStatusCode(HttpStatus.UNAUTHORIZED);

        return exchange.getResponse().setComplete();
    }

    @Override
    public int getOrder() {
        return -1;
    }
}
