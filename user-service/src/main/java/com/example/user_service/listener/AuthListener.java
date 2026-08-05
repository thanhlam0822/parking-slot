package com.example.user_service.listener;

import com.example.user_service.dto.response.auth.AuthDto;
import com.example.user_service.service.UserService;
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
    private static final String TOPIC_NAME = "user";
    private final UserService userService;

    private final ObjectMapper objectMapper;

    @KafkaListener(topics = TOPIC_NAME, groupId = "auth")
    public void consume(ConsumerRecord<String, AuthDto> auth) {
        AuthDto authDto = objectMapper.convertValue(auth.value(), AuthDto.class);
//        userService.saveUser(authDto);
    }
}
