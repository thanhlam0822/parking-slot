package com.example.auth_service.config;

import com.example.auth_service.dto.response.ApiResponse;
import com.fasterxml.jackson.databind.ObjectMapper;
import feign.Response;
import feign.codec.ErrorDecoder;
import lombok.extern.slf4j.Slf4j;

import java.io.InputStream;

@Slf4j
public class FeignErrorDecoder implements ErrorDecoder {
    private final ObjectMapper objectMapper = new ObjectMapper();

    @Override
    public Exception decode(String methodKey, Response response) {
        String errorMessage = "Hệ thống liên kết gặp sự cố. Vui lòng thử lại sau!";

        if (response.body() != null) {
            try (InputStream bodyIs = response.body().asInputStream()) {
                ApiResponse<?> apiResponse = objectMapper.readValue(bodyIs, ApiResponse.class);
                if (apiResponse != null && apiResponse.getMessage() != null) {
                    errorMessage = apiResponse.getMessage();
                }
            } catch (Exception e) {
                log.error("Không thể parse dữ liệu lỗi từ Feign Client ở method [{}]: {}", methodKey, e.getMessage());
            }
        } else {
            log.warn("Feign Client nhận response không có body từ method [{}] - Status: {}", methodKey, response.status());
        }

        return new RuntimeException(errorMessage);
    }
}