package com.example.parking_lot_service.repository;

import com.example.parking_lot_service.entity.OrderEntity;
import com.example.parking_lot_service.enums.OrderStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

@Repository
public interface OrderRepository extends JpaRepository<OrderEntity, Long> {
    Optional<OrderEntity> findByBookingId(Long bookingId);

    Optional<OrderEntity> findByLicensePlateAndStatus(String licensePlate, OrderStatus status);

    @Query(value = """
            SELECT COALESCE(SUM(o.fee), 0) 
            FROM `order` o 
            WHERE o.parking_lot_id IN (:parkingLotIds)
            AND DATE(o.end_time) = CURRENT_DATE() 
            AND status = 'COMPLETED'
            """, nativeQuery = true)
    BigDecimal totalOrderPriceToday(@Param("parkingLotIds") List<Long> parkingLotIds);

    @Query(value = """
            SELECT COUNT(o.id) 
            FROM `order` o 
            WHERE o.parking_lot_id IN (:parkingLotIds)
            AND (DATE(o.start_time) = CURRENT_DATE OR DATE(o.end_time) = CURRENT_DATE)
            """, nativeQuery = true)
    Long totalTrafficInOut(@Param("parkingLotIds") List<Long> parkingLotIds);
}
