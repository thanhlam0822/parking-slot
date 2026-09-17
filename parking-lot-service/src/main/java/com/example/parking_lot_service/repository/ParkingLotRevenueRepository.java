package com.example.parking_lot_service.repository;

import com.example.parking_lot_service.dto.response.parking_lot.RevenueByMonthProjection;
import com.example.parking_lot_service.entity.ParkingLotRevenueEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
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

    @Query("""
                SELECT COALESCE(SUM(r.amount), 0)
                FROM ParkingLotRevenueEntity r
                WHERE r.occurredAt >= :startOfDay AND r.occurredAt < :endOfDay
            """)
    BigDecimal getTotalRevenueBetween(
            @Param("startOfDay") LocalDateTime startOfDay,
            @Param("endOfDay") LocalDateTime endOfDay
    );

    @Query("""
                SELECT COUNT(r)
                FROM ParkingLotRevenueEntity r
                WHERE r.occurredAt >= :startOfDay AND r.occurredAt < :endOfDay
            """)
    Long getTotalTransaction(
            @Param("startOfDay") LocalDateTime startOfDay,
            @Param("endOfDay") LocalDateTime endOfDay
    );

    @Query(value = """
            SELECT
                CONCAT('T', m.month_num) AS label,
                COALESCE(SUM(r.amount), 0) AS revenue
            FROM (
                     SELECT 1 AS month_num UNION ALL SELECT 2 UNION ALL SELECT 3
                     UNION ALL SELECT 4 UNION ALL SELECT 5 UNION ALL SELECT 6
                     UNION ALL SELECT 7 UNION ALL SELECT 8 UNION ALL SELECT 9
                     UNION ALL SELECT 10 UNION ALL SELECT 11 UNION ALL SELECT 12
                 ) AS m
                     LEFT JOIN parking_lot_revenue r
                               ON MONTH(r.created_at) = m.month_num
                                   AND YEAR(r.created_at) = YEAR(CURDATE())
            GROUP BY m.month_num
            ORDER BY m.month_num;
                        """, nativeQuery = true)
    List<RevenueByMonthProjection> getRevenueByMonth();
}
