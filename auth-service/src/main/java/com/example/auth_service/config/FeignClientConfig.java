package com.example.auth_service.config;

import feign.RequestInterceptor;
import feign.codec.Encoder;
import feign.codec.ErrorDecoder;
import feign.form.spring.SpringFormEncoder;
import org.springframework.beans.factory.ObjectFactory;
import org.springframework.boot.autoconfigure.http.HttpMessageConverters;
import org.springframework.cloud.openfeign.support.SpringEncoder;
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

    @Bean
    public ErrorDecoder errorDecoder() {
        return new FeignErrorDecoder();
    }

    @Bean
    public Encoder feignFormEncoder(ObjectFactory<HttpMessageConverters> messageConverters) {
        return new SpringFormEncoder(new SpringEncoder(messageConverters));
    }
}
