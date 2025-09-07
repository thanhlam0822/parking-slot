package com.example.parking_lot_service.client;

import com.example.parking_lot_service.config.FeignClientConfig;
import com.example.parking_lot_service.dto.response.user.UserDto;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;

import java.util.List;

@FeignClient(value = "user-service", configuration = FeignClientConfig.class)
public interface UserClient {
    @GetMapping(value = "/user/find-by-id-in")
    List<UserDto> findByIdIn(@RequestParam List<Long> ids);

    @GetMapping(value = "/user/find-by-id")
    UserDto findById(@RequestParam Long id);
}
