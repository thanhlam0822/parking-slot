package com.example.parking_lot_service.service;

import com.example.parking_lot_service.entity.OrderEntity;
import com.example.parking_lot_service.repository.OrderRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.Optional;

@Service
@RequiredArgsConstructor
public class OrderService {
    private final OrderRepository orderRepository;

    public Optional<OrderEntity> findByBookingId(Long bookingId) {
        return orderRepository.findByBookingId(bookingId);
    }
}
