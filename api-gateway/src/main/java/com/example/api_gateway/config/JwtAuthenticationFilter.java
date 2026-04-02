package com.example.api_gateway.config;

import com.example.api_gateway.utils.JwtUtil;
import io.jsonwebtoken.Claims;
import io.micrometer.common.lang.NonNullApi;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.cloud.gateway.filter.GatewayFilterChain;
import org.springframework.cloud.gateway.filter.GlobalFilter;
import org.springframework.core.Ordered;
import org.springframework.http.HttpHeaders;
import org.springframework.http.server.reactive.ServerHttpRequest;
import org.springframework.stereotype.Component;
import org.springframework.web.server.ServerWebExchange;
import reactor.core.publisher.Mono;

@Component
@RequiredArgsConstructor
@Slf4j
@NonNullApi
public class JwtAuthenticationFilter implements GlobalFilter, Ordered {

    private final JwtUtil jwtUtil;

    @Override
    public Mono<Void> filter(ServerWebExchange exchange, GatewayFilterChain chain) {
        String token = null;
        String authHeader = exchange.getRequest().getHeaders().getFirst(HttpHeaders.AUTHORIZATION);
        if (authHeader != null && authHeader.startsWith("Bearer ")) {
            token = authHeader.substring(7);
        }

        if (token != null) {
            try {
                Claims claims = jwtUtil.extractAllClaims(token);

                Long userId = claims.get("userId", Long.class);
                Long authId = claims.get("authId",Long.class);
                String role = claims.get("role", String.class);
                String email = claims.get("email", String.class);
                String name = claims.get("name", String.class);


                ServerHttpRequest modifiedRequest = exchange.getRequest().mutate()
                        .header(HttpHeaders.AUTHORIZATION, "Bearer " + token)
                        .header("X-User-Id", String.valueOf(userId))
                        .header("X-Auth-Id", String.valueOf(authId))
                        .header("X-User-Role", role)
                        .header("X-User-Email", email != null ? email : "")
                        .header("X-User-Name", name != null ? name : "")
                        .build();

                return chain.filter(exchange.mutate().request(modifiedRequest).build());

            } catch (Exception e) {
                log.error("Token không hợp lệ hoặc đã hết hạn: {}", e.getMessage());
            }
        }

        return chain.filter(exchange);
    }


    @Override
    public int getOrder() {
        return -1;
    }
}