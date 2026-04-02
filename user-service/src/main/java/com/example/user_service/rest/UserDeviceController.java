package com.example.user_service.rest;

import com.example.user_service.config.CustomUserDetails;
import com.example.user_service.dto.request.RegisterDeviceRequestDto;
import com.example.user_service.service.UserDeviceService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/user-device")
@RequiredArgsConstructor
public class UserDeviceController {

    private final UserDeviceService userDeviceService;

    @PostMapping("/register-device")
    public ResponseEntity<String> registerDevice(@AuthenticationPrincipal CustomUserDetails currentUser,
                                                 @RequestBody RegisterDeviceRequestDto req) {
        userDeviceService.registerDevice(req, currentUser.getUserId());
        return ResponseEntity.ok("Đã cập nhật device token!");
    }
}
