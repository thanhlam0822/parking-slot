package com.example.user_service.service;

import com.example.user_service.dto.response.auth.AuthDto;
import com.example.user_service.dto.response.user.UserDto;
import com.example.user_service.entity.UserEntity;
import com.example.user_service.enums.Gender;
import com.example.user_service.repository.UserRepository;
import jakarta.persistence.EntityNotFoundException;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;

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

    public List<UserEntity> findByIdIn(List<Long> ids) {
        return userRepository.findByIdIn(ids);
    }

    public UserDto findById(Long id) {
        UserEntity userEntity = userRepository
                .findById(id)
                .orElseThrow(() -> new EntityNotFoundException("User not found with id: " + id));
        return UserDto
                .builder()
                .id(userEntity.getId())
                .name(userEntity.getName())
                .phoneNumber(userEntity.getPhoneNumber())
                .build();
    }
}
