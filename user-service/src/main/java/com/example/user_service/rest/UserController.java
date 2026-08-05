package com.example.user_service.rest;

import com.example.user_service.config.CustomUserDetails;
import com.example.user_service.dto.response.ApiResponse;
import com.example.user_service.dto.response.auth.AuthDto;
import com.example.user_service.dto.response.user.UserDto;
import com.example.user_service.entity.UserEntity;
import com.example.user_service.service.UserService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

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

    @GetMapping("/me/profile")
    public ResponseEntity<UserDto> getMyProfile(@AuthenticationPrincipal CustomUserDetails authUser) {
        return ResponseEntity.ok(userService.findByAuthId(authUser.getAuthId()));
    }
}
