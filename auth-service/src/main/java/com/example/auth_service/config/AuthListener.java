package com.example.auth_service.config;

import com.example.auth_service.dto.request.user.UserCreatedEventDto;
import com.example.auth_service.service.AuthService;
import com.example.auth_service.service.UserService;
import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.apache.kafka.clients.consumer.ConsumerRecord;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Service;

@Service
@Slf4j
@RequiredArgsConstructor
public class AuthListener {
    private static final String TOPIC_NAME = "parking-lot.owner.updated";
    private static final String USER_CREATED_TOPIC = "user.created.topic";
    private final UserService userService;
    private final AuthService authService;
    private final ObjectMapper objectMapper;

    @KafkaListener(topics = TOPIC_NAME, groupId = "auth")
    public void consume(ConsumerRecord<String, Long> userId) {
        Long id = objectMapper.convertValue(userId.value(), Long.class);
        userService.updateRoleOwner(id);
    }

    @KafkaListener(topics = USER_CREATED_TOPIC, groupId = "auth")
    public void handleDepositSucceeded(ConsumerRecord<String, UserCreatedEventDto> request) {
        try {
            UserCreatedEventDto eventDto =
                    objectMapper.convertValue(request.value(), UserCreatedEventDto.class);
            log.info("Received UserCreatedEvent for authId: {}, userId: {}", eventDto.getAuthId(), eventDto.getUserId());
            authService.updateUserId(eventDto.getAuthId(), eventDto.getUserId());
        } catch (Exception e) {
            log.error("Error processing Kafka message from topic {}: {}", USER_CREATED_TOPIC, e.getMessage(), e);
        }
    }
}

