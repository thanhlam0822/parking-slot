package com.example.auth_service.config;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.web.authentication.WebAuthenticationDetailsSource;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;

@Component
@RequiredArgsConstructor
@Slf4j
public class GatewayTrustFilter extends OncePerRequestFilter {

    @Override
    protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response, FilterChain filterChain)
            throws ServletException, IOException {

        try {
            String authHeader = request.getHeader("Authorization");
            if (authHeader != null && !authHeader.isEmpty()) {
                TokenContextHolder.setToken(authHeader);
            }

            String userIdStr = request.getHeader("X-User-Id");
            String authIdStr = request.getHeader("X-Auth-Id");
            String role = request.getHeader("X-User-Role");
            String email = request.getHeader("X-User-Email");

            if (userIdStr != null && SecurityContextHolder.getContext().getAuthentication() == null) {
                try {
                    Long userId = Long.parseLong(userIdStr);
                    Long authId = Long.parseLong(authIdStr);
                    CustomUserDetails userDetails = CustomUserDetails.builder()
                            .userId(userId)
                            .authId(authId)
                            .role(role)
                            .email(email)
                            .build();

                    UsernamePasswordAuthenticationToken authentication = new UsernamePasswordAuthenticationToken(
                            userDetails,
                            null,
                            userDetails.getAuthorities()
                    );

                    authentication.setDetails(new WebAuthenticationDetailsSource().buildDetails(request));

                    SecurityContextHolder.getContext().setAuthentication(authentication);

                    log.debug("Authenticated user from Gateway: ID={}, Role={}", userId, role);

                } catch (NumberFormatException e) {
                    log.error("Lỗi format ID - UserID: [{}], AuthID: [{}]", userIdStr, authIdStr);
                }
            }
            filterChain.doFilter(request, response);
        } finally {
            TokenContextHolder.clear();
        }
    }
}