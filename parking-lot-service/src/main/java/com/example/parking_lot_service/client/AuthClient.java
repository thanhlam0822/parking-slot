package com.example.parking_lot_service.client;

import com.example.parking_lot_service.dto.response.auth.AuthDto;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;

import java.util.List;

@FeignClient(value = "auth-service", url = "http://localhost:8081")
public interface AuthClient {
    @GetMapping(value = "/auth/get-by-id-in")
    List<AuthDto> getByIdIn(@RequestParam List<Long> ids);

    @GetMapping(value = "/auth/find-by-id")
    AuthDto findById(@RequestParam Long id);
}
