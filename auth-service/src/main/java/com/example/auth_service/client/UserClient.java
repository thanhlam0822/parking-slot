package com.example.auth_service.client;


import com.example.auth_service.config.FeignClientConfig;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;

@FeignClient(value = "user-service", configuration = FeignClientConfig.class)
public interface UserClient {
    @GetMapping(value = "/internal/users/id-map")
    Long getInternalUserId(@RequestParam("authId") Long authId);
}
