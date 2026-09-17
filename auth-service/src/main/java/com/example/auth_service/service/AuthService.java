package com.example.auth_service.service;

import com.example.auth_service.client.UserClient;
import com.example.auth_service.config.CustomUserDetails;
import com.example.auth_service.dto.request.auth.SaveAuthRequestDto;
import com.example.auth_service.dto.response.auth.AuthDto;
import com.example.auth_service.dto.response.auth.SaveAuthResponseDto;
import com.example.auth_service.entity.AuthEntity;
import com.example.auth_service.enums.ErrorCode;
import com.example.auth_service.enums.Role;
import com.example.auth_service.exception.AppException;
import com.example.auth_service.repository.AuthRepository;
import com.example.auth_service.utils.JwtUtil;
import jakarta.persistence.EntityNotFoundException;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.security.authentication.*;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

@Service
@RequiredArgsConstructor
@Slf4j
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
        if (Boolean.TRUE.equals(authRepository.existsByEmail(requestDto.getEmail()))) {
            throw new RuntimeException("Email đã được sử dụng!");
        }

        AuthEntity authEntity = AuthEntity.builder()
                .email(requestDto.getEmail())
                .password(passwordEncoder.encode(requestDto.getPassword()))
                .role(requestDto.getRole())
                .createdAt(LocalDateTime.now())
                .build();

        AuthEntity saved = authRepository.save(authEntity);

        SaveAuthResponseDto saveAuthResponseDto = SaveAuthResponseDto.builder()
                .authId(saved.getId())
                .name(requestDto.getName())
                .phoneNumber(requestDto.getPhoneNumber())
                .birthday(requestDto.getBirthday())
                .gender(requestDto.getGender())
                .address(requestDto.getAddress())
                .build();

        userClient.createUserProfile(saveAuthResponseDto);
        return saved;
    }

    @Transactional
    public void registerOwner(SaveAuthRequestDto requestDto) {
        requestDto.setRole(Role.OWNER);
        saveUser(requestDto);
    }

    public String login(String email, String password) {
        try {
            var auth = authenticationManager.authenticate(
                    new UsernamePasswordAuthenticationToken(email, password)
            );
            var userDetails = (CustomUserDetails) auth.getPrincipal();
            return jwtUtil.generateToken(userDetails);
        } catch (BadCredentialsException ex) {
            throw new AppException(ErrorCode.INVALID_CREDENTIALS);
        } catch (DisabledException ex) {
            throw new AppException(ErrorCode.ACCOUNT_DISABLED);
        } catch (LockedException ex) {
            throw new AppException(ErrorCode.ACCOUNT_LOCKED);
        }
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

    @Transactional
    public void updateUserId(Long authId, Long userId) {
        AuthEntity authEntity = authRepository.findById(authId)
                .orElseThrow(() -> new RuntimeException("Auth record not found for authId: " + authId));

        authEntity.setUserId(userId);
        authRepository.save(authEntity);
        log.info("Successfully linked userId: {} to authId: {}", userId, authId);
    }

    public Long getTotalOwnerRegister() {
        LocalDate today = LocalDate.now();
        LocalDateTime startOfDay = today.atStartOfDay();
        LocalDateTime endOfDay = today.plusDays(1).atStartOfDay();
        return authRepository.getTotalOwnerRegister(startOfDay, endOfDay);
    }
}