package com.example.parking_lot_service.service;

import com.example.parking_lot_service.entity.BookingEntity;
import com.example.parking_lot_service.entity.OrderEntity;
import com.example.parking_lot_service.repository.OrderRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.context.annotation.Lazy;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.Optional;

@Service
public class OrderService {
    private final OrderRepository orderRepository;
    private final BookingService bookingService;

    public OrderService(@Lazy OrderRepository orderRepository, @Lazy BookingService bookingService) {
        this.orderRepository = orderRepository;
        this.bookingService = bookingService;
    }

    public Optional<OrderEntity> findByBookingId(Long bookingId) {
        return orderRepository.findByBookingId(bookingId);
    }

    public void saveOrder(String licensePlate,
                          Long deviceIdIn,
                          Long deviceIdOut,
                          Long bookingId,
                          Long parkingLotId) {
        OrderEntity orderEntity = OrderEntity
                .builder()
                .licensePlate(licensePlate)
                .startTime(LocalDateTime.now())
                .deviceIdIn(deviceIdIn)
                .deviceIdOut(deviceIdOut)
                .parkingLotId(parkingLotId)
                .fee(new BigDecimal(0))
                .bookingId(bookingId)
                .build();
        orderRepository.save(orderEntity);
    }

    @Transactional
    public void userCheckIn(String licensePlate,
                            Long deviceIdIn,
                            Long deviceIdOut) {
        Optional<BookingEntity>
                bookingOptional = bookingService.findByLicensePlateToday(licensePlate);
        if (bookingOptional.isEmpty()) {
            return;
        }
        BookingEntity bookingEntity = bookingOptional.get();
        Long bookingId = bookingEntity.getId();
        Optional<OrderEntity> orderOptional = findByBookingId(bookingId);
        if (orderOptional.isPresent()) return;
        saveOrder(licensePlate, deviceIdIn, deviceIdOut, bookingId, bookingEntity.getParkingLotId());
    }
}
