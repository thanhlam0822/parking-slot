package com.example.user_service.rest;

import com.example.user_service.dto.response.ApiResponse;
import com.example.user_service.dto.response.auth.AuthDto;
import com.example.user_service.service.UserService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/internal/users")
public class UserInternalController {
    @Autowired
    private UserService userService;

    @GetMapping("/id-map")
    public Long getInternalUserId(@RequestParam("authId") Long authId) {
        return userService.findByAuthId(authId).getId();
    }

    @PostMapping
    public ResponseEntity<ApiResponse<Void>> createUserProfile(@RequestBody AuthDto requestDto) {
        userService.saveUser(requestDto);
        return ResponseEntity.ok(ApiResponse.ok("Tạo hồ sơ thành công!"));
    }
}
