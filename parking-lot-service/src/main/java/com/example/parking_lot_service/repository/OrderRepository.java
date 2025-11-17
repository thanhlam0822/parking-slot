package com.example.parking_lot_service.repository;

import com.example.parking_lot_service.entity.OrderEntity;
import com.example.parking_lot_service.enums.OrderStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface OrderRepository extends JpaRepository<OrderEntity, Long> {
    Optional<OrderEntity> findByBookingId(Long bookingId);

    Optional<OrderEntity> findByLicensePlateAndStatus(String licensePlate, OrderStatus status);
}
