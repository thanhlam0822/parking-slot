package com.example.auth_service.rest;

import com.example.auth_service.dto.request.auth.SaveAuthRequestDto;
import com.example.auth_service.dto.response.auth.AuthDto;
import com.example.auth_service.entity.AuthEntity;
import com.example.auth_service.security.CustomUserDetails;
import com.example.auth_service.service.AuthService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.List;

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

    @GetMapping("/is-authenticated")
    public ResponseEntity<CustomUserDetails> isAuthenticated(@AuthenticationPrincipal CustomUserDetails currentUser) {
        return ResponseEntity.ok(currentUser);
    }

    @GetMapping("/get-by-id-in")
    public ResponseEntity<List<AuthEntity>> getByIdIn(@RequestParam List<Long> ids) {
        return ResponseEntity.ok(authService.getByIdIn(ids));
    }

    @GetMapping("/find-by-id")
    public ResponseEntity<AuthDto> findById(@RequestParam Long id) {
        return ResponseEntity.ok(authService.findById(id));
    }
}