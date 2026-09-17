package com.example.auth_service.rest;

import com.example.auth_service.dto.request.auth.LoginRequest;
import com.example.auth_service.dto.request.auth.SaveAuthRequestDto;
import com.example.auth_service.dto.response.ApiResponse;
import com.example.auth_service.dto.response.auth.AuthDto;
import com.example.auth_service.entity.AuthEntity;
import com.example.auth_service.service.AuthService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/auth")
@RequiredArgsConstructor
public class AuthController {
    private final AuthService authService;

    @PostMapping(value = "/register")
    public AuthEntity registerUser(@RequestBody SaveAuthRequestDto requestDto) {
        return authService.saveUser(requestDto);
    }

    @PostMapping(value = "/register-owner")
    public ResponseEntity<ApiResponse<Void>> registerOwner(@RequestBody SaveAuthRequestDto requestDto) {
        authService.registerOwner(requestDto);
        return ResponseEntity.ok(ApiResponse.ok("Đăng ký thành công!"));
    }

    @GetMapping("/get-by-id-in")
    public ResponseEntity<List<AuthEntity>> getByIdIn(@RequestParam List<Long> ids) {
        return ResponseEntity.ok(authService.getByIdIn(ids));
    }

    @GetMapping("/find-by-id")
    public ResponseEntity<AuthDto> findById(@RequestParam Long id) {
        return ResponseEntity.ok(authService.findById(id));
    }

    @PostMapping("/login")
    public ResponseEntity<ApiResponse<String>> login(@RequestBody LoginRequest request) {
        String token = authService.login(request.getEmail(), request.getPassword());
        return ResponseEntity.ok(ApiResponse.ok("Login successful", token));
    }

    @GetMapping("/get-total-owner-register")
    public ResponseEntity<ApiResponse<Long>> getTotalOwnerRegister() {
        Long total = authService.getTotalOwnerRegister();
        return ResponseEntity.ok(ApiResponse.ok(total));
    }
}