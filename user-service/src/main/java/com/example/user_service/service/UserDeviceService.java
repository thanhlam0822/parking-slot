package com.example.user_service.service;

import com.example.user_service.dto.request.RegisterDeviceRequestDto;
import com.example.user_service.entity.UserDeviceEntity;
import com.example.user_service.repository.UserDeviceRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.Optional;

@Service
@RequiredArgsConstructor
public class UserDeviceService {
    private final UserDeviceRepository repository;

    @Transactional
    public void registerDevice(RegisterDeviceRequestDto requestDto, Long userId) {
        UserDeviceEntity device = findByUserId(userId)
                .orElse(new UserDeviceEntity());
        device.setUserId(userId);
        device.setDeviceToken(requestDto.getDeviceToken());
        device.setLastUpdated(LocalDateTime.now());
        repository.save(device);
    }

    public Optional<UserDeviceEntity> findByUserId(Long authId) {
        return repository.findByUserId(authId);
    }
}
