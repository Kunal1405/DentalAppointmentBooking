package com.Kunal.ApiGateway.config;

import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.security.Keys;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.cloud.gateway.filter.GatewayFilterChain;
import org.springframework.cloud.gateway.filter.GlobalFilter;
import org.springframework.core.Ordered;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Component;
import org.springframework.web.server.ServerWebExchange;
import reactor.core.publisher.Mono;

import javax.crypto.SecretKey;
import java.nio.charset.StandardCharsets;
import java.util.List;

@Component
public class JwtAuthFilter implements GlobalFilter, Ordered {

    @Value("${security.jwt.secret}")
    private String jwtSecret;

    @Override
    public Mono<Void> filter(ServerWebExchange exchange, GatewayFilterChain chain) {
        String path = exchange.getRequest().getPath().toString();
        String authHeader = exchange.getRequest().getHeaders().getFirst("Authorization");

        // Allow login and register endpoints without token
        if (path.startsWith("/auth/login") || path.startsWith("/auth/register")) {
            return chain.filter(exchange);
        }

        if (authHeader == null || !authHeader.startsWith("Bearer ")) {
            exchange.getResponse().setStatusCode(HttpStatus.UNAUTHORIZED);
            return exchange.getResponse().setComplete();
        }

        String token = authHeader.substring(7);

        try {
            SecretKey key = Keys.hmacShaKeyFor(jwtSecret.getBytes(StandardCharsets.UTF_8));
            Claims claims = Jwts.parser()
                    .setSigningKey(key)
                    .build()
                    .parseClaimsJws(token)
                    .getBody();

            String email = claims.get("email", String.class);
            String role = extractRole(claims);

            if (role == null) {
                return deny(exchange, HttpStatus.FORBIDDEN, "No role found in token");
            }

            // Role-based access control
            if (isAdminRoute(path) && !"ADMIN".equalsIgnoreCase(role)) {
                return deny(exchange, HttpStatus.FORBIDDEN, "Access denied. Admin role required.");
            }

            if (isUserRoute(path) && !"USER".equalsIgnoreCase(role) && !"ADMIN".equalsIgnoreCase(role)) {
                return deny(exchange, HttpStatus.FORBIDDEN, "Access denied. User role required.");
            }

            // Propagate user email downstream
            exchange = exchange.mutate()
                    .request(r -> r.headers(h -> h.add("X-User-Email", email)))
                    .build();

            System.out.printf(" [%s] %s -> %s%n", role, email, path);
            return chain.filter(exchange);

        } catch (Exception e) {
            return deny(exchange, HttpStatus.UNAUTHORIZED, "Invalid or expired token");
        }
    }

    // Extract single role value (supports array or string)
    private String extractRole(Claims claims) {
        Object rolesObj = claims.get("roles");
        if (rolesObj instanceof List<?> rolesList && !rolesList.isEmpty()) {
            return rolesList.get(0).toString().replace("ROLE_", "").toUpperCase();
        } else if (rolesObj instanceof String roleStr) {
            return roleStr.replace("ROLE_", "").toUpperCase();
        }
        return null;
    }

    private boolean isAdminRoute(String path) {
        return path.startsWith("/command/slots/generate")
                || path.startsWith("/command/appointments/cancel")
                || path.startsWith("/query/appointments/all");
    }

    private boolean isUserRoute(String path) {
        return path.startsWith("/command/appointments/book")
                || path.startsWith("/query/slots/available")
                || path.startsWith("/query/appointments/user");
    }

    private Mono<Void> deny(ServerWebExchange exchange, HttpStatus status, String message) {
        exchange.getResponse().setStatusCode(status);
        exchange.getResponse().getHeaders().add("Error-Message", message);
        return exchange.getResponse().setComplete();
    }

    @Override
    public int getOrder() {
        return -1;
    }
}
