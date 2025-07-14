package com.example.auth_service.service;

import com.example.auth_service.entity.AuthEntity;
import com.example.auth_service.enums.Role;
import com.example.auth_service.repository.AuthRepository;
import com.example.auth_service.security.CustomUserDetails;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;

import java.util.Optional;

@Service
@RequiredArgsConstructor
public class UserService implements UserDetailsService {
    private final AuthRepository authRepository;

    public AuthEntity findByEmail(String email) {
        return authRepository.findByEmail(email);
    }

    public AuthEntity save(AuthEntity authEntity) {
        return authRepository.save(authEntity);
    }

    @Override
    public UserDetails loadUserByUsername(String email) throws UsernameNotFoundException {
        AuthEntity authEntity = findByEmail(email);
        if (authEntity == null) {
            throw new UsernameNotFoundException("User not found");
        }
        return CustomUserDetails.fromEntity(authEntity);
    }

    public void updateRoleOwner(Long userId) {
        Optional<AuthEntity> authEntityOptional = authRepository.findById(userId);
        if (authEntityOptional.isEmpty()) return;
        AuthEntity authEntity = authEntityOptional.get();
        authEntity.setRole(Role.OWNER);
        authRepository.save(authEntity);
    }
}
