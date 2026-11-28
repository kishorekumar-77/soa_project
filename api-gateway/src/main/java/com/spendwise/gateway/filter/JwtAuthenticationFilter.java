package com.spendwise.gateway.filter;

import io.jsonwebtoken.Claims;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.cloud.gateway.filter.GatewayFilterChain;
import org.springframework.cloud.gateway.filter.GlobalFilter;
import org.springframework.core.Ordered;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.server.reactive.ServerHttpRequest;
import org.springframework.http.server.reactive.ServerHttpResponse;
import org.springframework.stereotype.Component;
import org.springframework.util.StringUtils;
import org.springframework.web.server.ServerWebExchange;
import reactor.core.publisher.Mono;

import java.util.List;

@Component
@RequiredArgsConstructor
@Slf4j
public class JwtAuthenticationFilter implements GlobalFilter, Ordered {

    private final JwtUtils jwtUtils;

    private static final List<String> OPEN_ENDPOINTS = List.of(
            "/api/auth/login",
            "/api/auth/register",
            "/v3/api-docs",
            "/swagger-ui",
            "/actuator"
    );

    /**
     * SECURITY: This filter ALWAYS strips client-supplied identity headers
     * (X-User-Id, X-User-Name, X-User-Role) to prevent spoofing/IDOR attacks.
     * Only the Gateway adds trusted identity headers after JWT validation.
     */
    @Override
    public Mono<Void> filter(ServerWebExchange exchange, GatewayFilterChain chain) {
        ServerHttpRequest request = exchange.getRequest();
        String path = request.getURI().getPath();

        // SECURITY: Always strip client-supplied identity headers — even on open endpoints.
        // A malicious client must NEVER be able to inject a fake X-User-Id or X-User-Role.
        ServerHttpRequest.Builder sanitizedBuilder = request.mutate();
        sanitizedBuilder.headers(headers -> {
            headers.remove("X-User-Id");
            headers.remove("X-User-Name");
            headers.remove("X-User-Role");
        });

        boolean isOpenEndpoint = OPEN_ENDPOINTS.contains(path)
                || path.startsWith("/v3/api-docs/")
                || path.startsWith("/swagger-ui/")
                || path.equals("/actuator")
                || path.startsWith("/actuator/");

        if (isOpenEndpoint) {
            return chain.filter(exchange.mutate().request(sanitizedBuilder.build()).build());
        }

        if (!request.getHeaders().containsKey(HttpHeaders.AUTHORIZATION)) {
            log.warn("Missing Authorization Header for protected path: {}", path);
            return onError(exchange, "Missing Authorization Header", HttpStatus.UNAUTHORIZED);
        }

        String authHeader = request.getHeaders().getFirst(HttpHeaders.AUTHORIZATION);
        if (!StringUtils.hasText(authHeader) || !authHeader.startsWith("Bearer ")) {
            return onError(exchange, "Invalid Authorization Header format", HttpStatus.UNAUTHORIZED);
        }

        String token = authHeader.substring(7);
        if (!jwtUtils.validateToken(token)) {
            log.warn("Invalid or Expired JWT Token for path: {}", path);
            return onError(exchange, "Invalid or Expired JWT Token", HttpStatus.UNAUTHORIZED);
        }

        Claims claims = jwtUtils.getClaims(token);
        String username = claims.getSubject();
        Object userIdObj = claims.get("userId");
        String userId = userIdObj != null ? String.valueOf(userIdObj) : null;
        String role = claims.get("role", String.class);
        if (!StringUtils.hasText(username) || !StringUtils.hasText(userId)
                || !("ROLE_USER".equals(role) || "ROLE_ADMIN".equals(role))) {
            return onError(exchange, "Invalid JWT claims", HttpStatus.UNAUTHORIZED);
        }
        try {
            if (Long.parseLong(userId) <= 0) {
                return onError(exchange, "Invalid JWT claims", HttpStatus.UNAUTHORIZED);
            }
        } catch (NumberFormatException e) {
            return onError(exchange, "Invalid JWT claims", HttpStatus.UNAUTHORIZED);
        }

        // Add TRUSTED identity headers derived from verified JWT claims only
        sanitizedBuilder
                .header("X-User-Id", userId)
                .header("X-User-Name", username)
                .header("X-User-Role", role);

        ServerHttpRequest modifiedRequest = sanitizedBuilder.build();
        return chain.filter(exchange.mutate().request(modifiedRequest).build());
    }

    private Mono<Void> onError(ServerWebExchange exchange, String err, HttpStatus httpStatus) {
        ServerHttpResponse response = exchange.getResponse();
        response.setStatusCode(httpStatus);
        return response.setComplete();
    }

    @Override
    public int getOrder() {
        return -1;
    }
}
