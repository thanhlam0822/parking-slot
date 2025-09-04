package com.example.parking_lot_service.service;

import com.example.parking_lot_service.dto.request.order.SaveOrderRequestDto;
import com.example.parking_lot_service.entity.OrderEntity;
import com.example.parking_lot_service.repository.OrderRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.Optional;

@Service
@RequiredArgsConstructor
public class OrderService {
    private final OrderRepository orderRepository;

    public Optional<OrderEntity> findByBookingId(Long bookingId) {
        return orderRepository.findByBookingId(bookingId);
    }

    public void saveOrder(SaveOrderRequestDto requestDto) {
        OrderEntity orderEntity = OrderEntity
                .builder()
                .licensePlate(requestDto.getLicensePlate())
                .startTime(LocalDateTime.now())
                .deviceIdIn(requestDto.getDeviceIdIn())
                .parkingLotId(requestDto.getParkingLotId())
                .fee(new BigDecimal(0))
                .bookingId(requestDto.getBookingId())
                .build();
        orderRepository.save(orderEntity);
    }
}
