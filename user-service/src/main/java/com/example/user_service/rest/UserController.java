package com.example.user_service.rest;

import com.example.user_service.config.CustomUserDetails;
import com.example.user_service.dto.response.ApiResponse;
import com.example.user_service.dto.response.user.UserDto;
import com.example.user_service.dto.response.user.UserProfileResponse;
import com.example.user_service.entity.UserEntity;
import com.example.user_service.service.UserService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/user")
@RequiredArgsConstructor
public class UserController {
    private final UserService userService;

    @GetMapping("/find-by-id-in")
    public List<UserEntity> findByIdIn(@RequestParam List<Long> ids) {
        return userService.findByIdIn(ids);
    }

    @GetMapping("/find-by-id")
    public ResponseEntity<UserDto> findById(@RequestParam Long id) {
        return ResponseEntity.ok(userService.findById(id));
    }

    @GetMapping("/profile/me")
    public ResponseEntity<ApiResponse<UserProfileResponse>> getMyProfile(@AuthenticationPrincipal CustomUserDetails currentUser) {
        UserProfileResponse profile = userService.getMyProfile(currentUser.getUserId());
        return ResponseEntity.ok(ApiResponse.ok("", profile));
    }
}
