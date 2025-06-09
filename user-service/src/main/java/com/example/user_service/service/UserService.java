package com.example.user_service.service;

import com.example.user_service.dto.response.auth.AuthDto;
import com.example.user_service.entity.UserEntity;
import com.example.user_service.enums.Gender;
import com.example.user_service.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class UserService {

    private final UserRepository userRepository;

    public void saveUser(AuthDto requestDto) {
        UserEntity userEntity = UserEntity.builder()
                .id(requestDto.getAuthId())
                .name(requestDto.getName())
                .phoneNumber(requestDto.getPhoneNumber())
                .birthday(requestDto.getBirthday())
                .gender(Gender.valueOf(requestDto.getGender()))
                .address(requestDto.getAddress())
                .avatarUrl(requestDto.getAvatarUrl())
                .build();
        userRepository.save(userEntity);
    }
}
