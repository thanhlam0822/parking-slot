package com.example.parking_lot_service.service;

import com.example.parking_lot_service.dto.request.PaymentSuccessEventDto;
import com.example.parking_lot_service.dto.request.booking.CreateBookingRequest;
import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.RequiredArgsConstructor;
import org.apache.kafka.clients.consumer.ConsumerRecord;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class BookingEventHandler {
    private final ObjectMapper objectMapper;
    private final BookingService bookingService;

    @KafkaListener(topics = "deposit-succeeded-topic", groupId = "booking-service")
    public void handleDepositSucceeded(ConsumerRecord<String, PaymentSuccessEventDto> request) {
        PaymentSuccessEventDto eventDto =
                objectMapper.convertValue(request.value(), PaymentSuccessEventDto.class);
        System.err.println(eventDto);
//        bookingService.bookingSlot(eventDto);
    }
}
