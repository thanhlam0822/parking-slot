package com.example.user_service.service;

import com.example.user_service.dto.request.UserCreatedEventDto;
import com.example.user_service.dto.response.auth.AuthDto;
import com.example.user_service.dto.response.user.UserDto;
import com.example.user_service.dto.response.user.UserProfileResponse;
import com.example.user_service.entity.UserEntity;
import com.example.user_service.enums.Gender;
import com.example.user_service.repository.UserRepository;
import jakarta.persistence.EntityNotFoundException;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
@Slf4j
public class UserService {
    private static final String USER_CREATED_TOPIC = "user.created.topic";
    private final UserRepository userRepository;
    private final FileStorageService fileStorageService;
    private final KafkaTemplate<String, Object> kafkaTemplate;

    @Transactional
    public void saveUser(AuthDto requestDto) {
        if (Boolean.TRUE.equals(userRepository.existsByPhoneNumber(requestDto.getPhoneNumber()))) {
            throw new RuntimeException("Số điện thoại đã tồn tại trên hệ thống!");
        }

        UserEntity userEntity = UserEntity.builder()
                .name(requestDto.getName())
                .phoneNumber(requestDto.getPhoneNumber())
                .birthday(requestDto.getBirthday())
                .gender(Gender.valueOf(requestDto.getGender()))
                .address(requestDto.getAddress())
                .avatarUrl(null)
                .authId(requestDto.getAuthId())
                .build();

        UserEntity savedUser = userRepository.save(userEntity);

        UserCreatedEventDto eventDto = UserCreatedEventDto.builder()
                .authId(savedUser.getAuthId())
                .userId(savedUser.getId())
                .build();

        kafkaTemplate.send(USER_CREATED_TOPIC, eventDto);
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

    public UserDto findByAuthId(Long authId) {
        UserEntity userEntity = userRepository
                .findByAuthId(authId)
                .orElseThrow(() -> new EntityNotFoundException("User not found with auth id: " + authId));
        return UserDto
                .builder()
                .id(userEntity.getId())
                .name(userEntity.getName())
                .phoneNumber(userEntity.getPhoneNumber())
                .build();
    }

    @Transactional(readOnly = true)
    public UserProfileResponse getMyProfile(Long userId) {
        log.info("Fetching user profile for authId: {}", userId);

        UserEntity user = userRepository.findById(userId)
                .orElseThrow(() -> new RuntimeException("Không tìm thấy thông tin người dùng cho Auth ID: " + userId));

        return UserProfileResponse.builder()
                .id(user.getId())
                .authId(user.getAuthId())
                .name(user.getName())
                .phoneNumber(user.getPhoneNumber())
                .birthday(user.getBirthday())
                .gender(user.getGender())
                .address(user.getAddress())
                .avatarUrl(user.getAvatarUrl())
                .build();
    }
}
