package com.example.auth_service.service;

import com.example.auth_service.client.UserClient;
import com.example.auth_service.dto.request.auth.SaveAuthRequestDto;
import com.example.auth_service.dto.response.auth.AuthDto;
import com.example.auth_service.dto.response.auth.SaveAuthResponseDto;
import com.example.auth_service.dto.response.user.UserDto;
import com.example.auth_service.entity.AuthEntity;
import com.example.auth_service.repository.AuthRepository;
import com.example.auth_service.config.CustomUserDetails;
import com.example.auth_service.utils.JwtUtil;
import jakarta.persistence.EntityNotFoundException;
import lombok.RequiredArgsConstructor;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
public class AuthService {

    private final PasswordEncoder passwordEncoder;
    private final AuthenticationManager authenticationManager;
    private final KafkaTemplate<String, Object> kafkaTemplate;
    private final JwtUtil jwtUtil;
    private final UserService userService;
    private final AuthRepository authRepository;
    private final UserClient userClient;

    @Transactional
    public AuthEntity saveUser(SaveAuthRequestDto requestDto) {
        AuthEntity authEntity = AuthEntity
                .builder()
                .email(requestDto.getEmail())
                .password(passwordEncoder.encode(requestDto.getPassword()))
                .role(requestDto.getRole())
                .build();
        AuthEntity saved = userService.save(authEntity);
        SaveAuthResponseDto saveAuthResponseDto = SaveAuthResponseDto.builder()
                .authId(saved.getId())
                .name(requestDto.getName())
                .phoneNumber(requestDto.getPhoneNumber())
                .birthday(requestDto.getBirthday())
                .gender(requestDto.getGender())
                .address(requestDto.getAddress())
                .avatarUrl(requestDto.getAvatarUrl())
                .build();
        kafkaTemplate.send("user", saveAuthResponseDto);
        return saved;
    }

    public String login(String email, String password) {
        var auth = authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(
                        email,
                        password
                )
        );
        var userDetails = (CustomUserDetails) auth.getPrincipal();
        Long userId = userClient.getInternalUserId(userDetails.getAuthId());
        return jwtUtil.generateToken(userDetails, userId);
    }

    public List<AuthEntity> getByIdIn(List<Long> ids) {
        return authRepository.findByIdIn(ids);
    }

    public AuthDto findById(Long id) {
        AuthEntity authEntity = authRepository
                .findById(id)
                .orElseThrow(() -> new EntityNotFoundException("Auth not found with id: " + id));
        return AuthDto
                .builder()
                .id(authEntity.getId())
                .email(authEntity.getEmail())
                .build();
    }
}