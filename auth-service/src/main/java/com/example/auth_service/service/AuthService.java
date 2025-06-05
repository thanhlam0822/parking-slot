package com.example.auth_service.service;

import com.example.auth_service.dto.request.auth.SaveAuthRequestDto;
import com.example.auth_service.entity.AuthEntity;
import com.example.auth_service.security.CustomUserDetails;
import com.example.auth_service.utils.JwtUtil;
import lombok.RequiredArgsConstructor;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class AuthService {

    private final PasswordEncoder passwordEncoder;
    private final AuthenticationManager authenticationManager;
    private final KafkaTemplate<String, Object> kafkaTemplate;
    private final JwtUtil jwtUtil;
    private final UserService userService;

    public AuthEntity saveUser(SaveAuthRequestDto requestDto) {
        AuthEntity authEntity = AuthEntity
                .builder()
                .email(requestDto.getEmail())
                .password(passwordEncoder.encode(requestDto.getPassword()))
                .role(requestDto.getRole())
                .build();
        AuthEntity savedUser = userService.save(authEntity);
        kafkaTemplate.send("users", savedUser);
        return savedUser;
    }

    public String login(String email, String password) {
        var auth = authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(
                        email,
                        password
                )
        );
        var userDetails = (CustomUserDetails) auth.getPrincipal();
        return jwtUtil.generateToken(userDetails);
    }
}