package com.example.parking_lot_service.repository;

import com.example.parking_lot_service.entity.ParkingLotRevenueEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

@Repository
public interface ParkingLotRevenueRepository extends JpaRepository<ParkingLotRevenueEntity, Long> {
    interface DailyRevenueProjection {
        LocalDate getDay();

        BigDecimal getTotal();
    }

    @Query("""
                SELECT DATE(r.occurredAt) AS day,
                       SUM(r.amount) AS total
                FROM ParkingLotRevenueEntity r
                WHERE r.parkingLotId IN (SELECT p.id FROM ParkingLotEntity p WHERE p.ownerId = :ownerId)
                  AND r.occurredAt >= :start
                  AND r.occurredAt < :end
                GROUP BY DATE(r.occurredAt)
                ORDER BY DATE(r.occurredAt)
            """)
    List<DailyRevenueProjection> getWeeklyRevenueForOwner(
            Long ownerId,
            LocalDateTime start,
            LocalDateTime end
    );
}
