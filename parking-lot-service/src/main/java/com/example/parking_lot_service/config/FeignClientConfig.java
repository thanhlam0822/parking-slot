package com.example.parking_lot_service.config;

import com.example.parking_lot_service.security.CustomUserDetails;
import feign.RequestInterceptor;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;

@Configuration
public class FeignClientConfig {

    @Bean
    public RequestInterceptor requestInterceptor() {
        return requestTemplate -> {

            String token = TokenContextHolder.getToken();
            if (token != null && !token.trim().isEmpty()) {
                if (!token.toLowerCase().startsWith("bearer ")) {
                    requestTemplate.header("Authorization", "Bearer " + token);
                } else {
                    requestTemplate.header("Authorization", token);
                }
            }

            Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
            if (authentication != null && authentication.getPrincipal() instanceof CustomUserDetails userDetails) {


                requestTemplate.header("X-User-Id", String.valueOf(userDetails.getUserId()));

                if (userDetails.getRole() != null) {
                    requestTemplate.header("X-User-Role", userDetails.getRole());
                }

                if (userDetails.getEmail() != null) {
                    requestTemplate.header("X-User-Email", userDetails.getEmail());
                }
            }
        };
    }
}
