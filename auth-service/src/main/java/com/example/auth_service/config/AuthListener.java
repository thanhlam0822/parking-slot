package com.example.auth_service.config;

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
    private final UserService userService;

    private final ObjectMapper objectMapper;

    @KafkaListener(topics = TOPIC_NAME, groupId = "auth")
    public void consume(ConsumerRecord<String, Long> userId) {
        Long id = objectMapper.convertValue(userId.value(), Long.class);
        userService.updateRoleOwner(id);
    }
}

