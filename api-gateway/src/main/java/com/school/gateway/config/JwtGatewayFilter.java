package com.school.gateway.config;

import io.jsonwebtoken.Claims;
import io.jsonwebtoken.ExpiredJwtException;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.MalformedJwtException;
import io.jsonwebtoken.security.Keys;
import io.jsonwebtoken.security.SignatureException;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.cloud.gateway.filter.GatewayFilter;
import org.springframework.cloud.gateway.filter.factory.AbstractGatewayFilterFactory;
import org.springframework.core.io.buffer.DataBuffer;
import org.springframework.http.HttpMethod;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.server.reactive.ServerHttpRequest;
import org.springframework.http.server.reactive.ServerHttpResponse;
import org.springframework.stereotype.Component;
import org.springframework.web.server.ServerWebExchange;
import reactor.core.publisher.Mono;

import javax.crypto.SecretKey;
import java.nio.charset.StandardCharsets;
import java.time.LocalDateTime;

@Component
public class JwtGatewayFilter extends AbstractGatewayFilterFactory<Object> {

    private static final Logger log = LoggerFactory.getLogger(JwtGatewayFilter.class);

    @Value("${jwt.secret:12345678901234567890123456789012345678901234567890}")
    private String secret;

    public JwtGatewayFilter() {
        super(Object.class);
    }

    @Override
    public GatewayFilter apply(Object config) {
        return (exchange, chain) -> {
            String path = exchange.getRequest().getURI().getPath();

            if (path.startsWith("/api/auth") || path.startsWith("/actuator")) {
                return chain.filter(exchange);
            }

            String authHeader = exchange.getRequest().getHeaders().getFirst("Authorization");
            if (authHeader == null || !authHeader.trim().startsWith("Bearer ")) {
                log.warn("Unauthorized access to {}: Missing or invalid Authorization header", path);
                return onError(exchange, HttpStatus.UNAUTHORIZED, "Unauthorized",
                        "Missing or invalid Authorization header. Must start with 'Bearer <token>'");
            }

            String token = authHeader.trim().substring(7).trim();
            if (token.isEmpty() || token.equalsIgnoreCase("null") || token.equals("{{token}}")) {
                return onError(exchange, HttpStatus.UNAUTHORIZED, "Unauthorized",
                        "JWT Token is empty or uninitialized placeholder");
            }

            Claims claims;
            try {
                SecretKey key = Keys.hmacShaKeyFor(secret.getBytes(StandardCharsets.UTF_8));
                claims = Jwts.parser()
                        .verifyWith(key)
                        .build()
                        .parseSignedClaims(token)
                        .getPayload();
            } catch (ExpiredJwtException e) {
                log.warn("Expired JWT token on {}: {}", path, e.getMessage());
                return onError(exchange, HttpStatus.UNAUTHORIZED, "Unauthorized",
                        "JWT Token has expired. Please login again to obtain a new token.");
            } catch (SignatureException e) {
                return onError(exchange, HttpStatus.UNAUTHORIZED, "Unauthorized",
                        "Invalid JWT token signature. Authentication failed.");
            } catch (MalformedJwtException e) {
                return onError(exchange, HttpStatus.UNAUTHORIZED, "Unauthorized",
                        "Malformed JWT token structure. Authentication failed.");
            } catch (Exception e) {
                return onError(exchange, HttpStatus.UNAUTHORIZED, "Unauthorized",
                        "Invalid JWT token: " + e.getMessage());
            }

            String username = claims.getSubject();
            String rawRole = claims.get("role", String.class);
            String role = (rawRole != null && !rawRole.isBlank()) ? rawRole : "STUDENT";
            String normalizedRole = role.toUpperCase().replace("ROLE_", "").trim();
            HttpMethod method = exchange.getRequest().getMethod();

            if (path.startsWith("/api/students") && method == HttpMethod.DELETE && !"ADMIN".equals(normalizedRole)) {
                return onError(exchange, HttpStatus.FORBIDDEN, "Forbidden",
                        "Access denied: Only ADMIN role is authorized to delete student records");
            }

            if (path.startsWith("/api/students") && (method == HttpMethod.POST || method == HttpMethod.PUT)
                    && !"ADMIN".equals(normalizedRole) && !"TEACHER".equals(normalizedRole)) {
                return onError(exchange, HttpStatus.FORBIDDEN, "Forbidden",
                        "Access denied: STUDENT role is not authorized to create or modify student profiles");
            }

            if (path.startsWith("/api/attendance") && (method == HttpMethod.POST || method == HttpMethod.PUT || method == HttpMethod.DELETE)
                    && !"ADMIN".equals(normalizedRole) && !"TEACHER".equals(normalizedRole)) {
                return onError(exchange, HttpStatus.FORBIDDEN, "Forbidden",
                        "Access denied: STUDENT role is not authorized to submit or modify attendance records");
            }

            if (path.startsWith("/api/results") && (method == HttpMethod.POST || method == HttpMethod.PUT || method == HttpMethod.DELETE)
                    && !"ADMIN".equals(normalizedRole) && !"TEACHER".equals(normalizedRole)) {
                return onError(exchange, HttpStatus.FORBIDDEN, "Forbidden",
                        "Access denied: STUDENT role is not authorized to submit or modify exam results");
            }

            if (path.startsWith("/api/reports") && (method == HttpMethod.POST || method == HttpMethod.DELETE)
                    && !"ADMIN".equals(normalizedRole) && !"TEACHER".equals(normalizedRole)) {
                return onError(exchange, HttpStatus.FORBIDDEN, "Forbidden",
                        "Access denied: STUDENT role is not authorized to generate or delete academic reports");
            }

            ServerHttpRequest mutatedRequest = exchange.getRequest().mutate()
                    .header("X-User-Name", username)
                    .header("X-User-Role", normalizedRole)
                    .build();

            return chain.filter(exchange.mutate().request(mutatedRequest).build());
        };
    }

    private Mono<Void> onError(ServerWebExchange exchange, HttpStatus status, String error, String message) {
        ServerHttpResponse response = exchange.getResponse();
        response.setStatusCode(status);
        response.getHeaders().setContentType(MediaType.APPLICATION_JSON);

        String path = exchange.getRequest().getURI().getPath();
        String jsonBody = String.format(
                "{\"timestamp\":\"%s\",\"status\":%d,\"error\":\"%s\",\"message\":\"%s\",\"path\":\"%s\"}",
                LocalDateTime.now(),
                status.value(),
                error,
                message.replace("\"", "\\\""),
                path
        );

        byte[] bytes = jsonBody.getBytes(StandardCharsets.UTF_8);
        DataBuffer buffer = response.bufferFactory().wrap(bytes);
        return response.writeWith(Mono.just(buffer));
    }
}
