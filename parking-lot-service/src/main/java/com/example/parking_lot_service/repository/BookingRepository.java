package com.example.parking_lot_service.repository;

import com.example.parking_lot_service.dto.response.booking.GetBookingByStatusProjection;
import com.example.parking_lot_service.entity.BookingEntity;
import com.example.parking_lot_service.enums.BookingStatus;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@Repository
public interface BookingRepository extends JpaRepository<BookingEntity, Long> {
    @Query(value = """
            SELECT b.time_start_order                                     as timeStartOrder,
                   pl.name                                                as name,
                   b.code                                                 as code,
                   b.status                                               as status,
                   DATE_ADD(b.time_start_order, INTERVAL duration MINUTE) as timeEndOrder,
                   pl.address                                             as address,
                   b.txn_ref                                              as txnRef,
                   pl.id                                                  as parkingLotId
            FROM booking b
                     JOIN parking_lot pl ON pl.id = b.parking_lot_id
            WHERE b.status = :status
            AND b.user_id = :userId
            ORDER BY IF(DATE(b.time_start_order) = CURDATE(), 0, 1),
                     CASE
                         WHEN DATE(b.time_start_order) = CURDATE()
                             THEN ABS(TIMESTAMPDIFF(SECOND, b.time_start_order, NOW())) END,
                     CASE
                         WHEN DATE(b.time_start_order) <> CURDATE()
                             THEN b.time_start_order END DESC
            """, nativeQuery = true, countQuery = """
            SELECT count(*)
            FROM booking b
                     JOIN parking_lot pl ON pl.id = b.parking_lot_id
            WHERE b.status = :status
            AND b.user_id = :userId
            """)
    Page<GetBookingByStatusProjection> findActiveBooking(@Param("status") String status,
                                                         Pageable pageable,
                                                         @Param("userId") Long userId);

    Optional<BookingEntity> findByCode(String code);

    @Query(value = """
            SELECT *
            FROM booking
            WHERE license_plate = :licensePlate
              AND status = 'SUCCESS' ORDER BY time 
              LIMIT 1;
            """, nativeQuery = true)
    Optional<BookingEntity> findByLicensePlate(String licensePlate);

    @Query(value = """
            SELECT COALESCE(SUM(b.price), 0) 
            FROM booking b 
            WHERE b.parking_lot_id IN (:parkingLotIds)
            AND DATE(b.time) = CURRENT_DATE()
            """, nativeQuery = true)
    BigDecimal totalBookingPriceToday(@Param("parkingLotIds") List<Long> parkingLotIds);

    List<BookingEntity> findByStatusAndTimeBefore(BookingStatus status, LocalDateTime timeBefore);

    Optional<BookingEntity> findByTxnRef(String txnRef);
}
