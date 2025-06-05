package com.example.auth_service.rest;

import com.example.auth_service.dto.request.auth.SaveAuthRequestDto;
import com.example.auth_service.entity.AuthEntity;
import com.example.auth_service.service.AuthService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/auth")
@RequiredArgsConstructor
public class AuthController {

    private final AuthService authService;


    @PostMapping("/register")
    public AuthEntity registerUser(@RequestBody SaveAuthRequestDto requestDto) {
        return authService.saveUser(requestDto);
    }

    @GetMapping("/login")
    public String login(@RequestParam String email, @RequestParam String password) {
        return authService.login(email, password);
    }

}