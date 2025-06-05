package com.example.user_service.service;

import com.example.user_service.config.CustomUserDetails;
import com.example.user_service.core.BaseService;
import com.example.user_service.dto.request.SaveUserRequestDto;
import com.example.user_service.entity.UserEntity;
import com.example.user_service.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class UserService extends BaseService<UserEntity, UserRepository> implements UserDetailsService {
    private final PasswordEncoder passwordEncoder;

    public UserEntity saveUser(SaveUserRequestDto requestDto) {
        UserEntity userEntity = UserEntity.builder()
                .password(passwordEncoder.encode(requestDto.getPassword()))
                .name(requestDto.getName())
                .email(requestDto.getEmail())
                .phoneNumber(requestDto.getPhoneNumber())
                .birthday(requestDto.getBirthday())
                .gender(requestDto.getGender())
                .role(requestDto.getRole())
                .address(requestDto.getAddress())
                .avatarUrl(requestDto.getAvatarUrl())
                .build();
        return save(userEntity);
    }

    public UserEntity findByEmail(String email) {
        return repository.findByEmail(email);
    }

    @Override
    public UserDetails loadUserByUsername(String email) throws UsernameNotFoundException {
        UserEntity user = findByEmail(email);
        if (user == null) {
            throw new UsernameNotFoundException("User not found");
        }
        return CustomUserDetails.fromEntity(user);
    }
}
