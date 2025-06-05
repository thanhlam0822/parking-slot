package com.example.auth_service.service;

import com.example.auth_service.entity.AuthEntity;
import com.example.auth_service.repository.AuthRepository;
import com.example.auth_service.security.CustomUserDetails;
import com.example.auth_service.utils.JwtUtil;
import lombok.RequiredArgsConstructor;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class AuthService implements UserDetailsService {

    private final AuthRepository authRepository;
    private final PasswordEncoder passwordEncoder;
    private final AuthenticationManager authenticationManager;
    private final KafkaTemplate<String, Object> kafkaTemplate;
    private JwtUtil jwtUtil;

    public AuthEntity saveUser(AuthEntity user) {
        user.setPassword(passwordEncoder.encode(user.getPassword()));
        AuthEntity savedUser = authRepository.save(user);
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

    public AuthEntity findByEmail(String email) {
        return authRepository.findByEmail(email);
    }

    @Override
    public UserDetails loadUserByUsername(String email) throws UsernameNotFoundException {
        AuthEntity authEntity = authRepository.findByEmail(email);
        if (authEntity == null) {
            throw new UsernameNotFoundException("User not found");
        }
        return CustomUserDetails.fromEntity(authEntity);
    }
}