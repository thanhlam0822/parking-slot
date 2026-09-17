package com.example.parking_lot_service.repository;

import com.example.parking_lot_service.entity.ParkingLotEntity;
import com.example.parking_lot_service.enums.ParkingLotStatus;
import com.example.parking_lot_service.enums.VerificationStatus;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.List;

@Repository
public interface ParkingLotRepository extends JpaRepository<ParkingLotEntity, Long> {
    @Query(value = """
            SELECT p.*
            FROM parking_lot p
            WHERE p.status = 'ACTIVE'
            ORDER BY ST_Distance_Sphere(
                             POINT(p.longitude, p.latitude),
                             POINT(:longitude, :latitude)
                         )
            LIMIT 10
            """,
            nativeQuery = true)
    List<ParkingLotEntity> getNearestParkingLots(BigDecimal latitude,
                                                 BigDecimal longitude);

    @Query("""
            SELECT p FROM ParkingLotEntity p
            JOIN ParkingLotVerificationEntity plv ON p.id = plv.parkingLotId
            WHERE (:verifiedStatus IS NULL OR plv.status = :verifiedStatus)
              AND (:keyword IS NULL OR TRIM(:keyword) = '' OR LOWER(p.name) LIKE LOWER(CONCAT('%', :keyword, '%')))
              ORDER BY p.createdAt DESC
            """)
    Page<ParkingLotEntity> getParkingLotsByVerificationStatus(
            Pageable pageable,
            @Param("verifiedStatus") VerificationStatus verifiedStatus,
            @Param("keyword") String keyword
    );

    @Query(value = """
            SELECT p.*
            FROM parking_lot p
            WHERE (p.name LIKE CONCAT('%', :keyword, '%')
                   OR p.address LIKE CONCAT('%', :keyword, '%'))
              AND p.status = 'ACTIVE'
            ORDER BY ST_Distance_Sphere(
                             POINT(p.longitude, p.latitude),
                             POINT(:longitude, :latitude)
                         )
            """,
            nativeQuery = true)
    List<ParkingLotEntity> filterParkingLots(String keyword,
                                             BigDecimal latitude,
                                             BigDecimal longitude);

    @Query(value = "SELECT available FROM parking_lot WHERE id = :id FOR UPDATE", nativeQuery = true)
    Integer getAvailableSlots(Long id);

    @Transactional
    @Modifying
    @Query("UPDATE ParkingLotEntity p set p.available = p.available - 1 where p.id = :id")
    void decreaseAvailableSlots(Long id);

    @Modifying
    @Query("UPDATE ParkingLotEntity p set p.available = p.available + 1 where p.id = :id")
    @Transactional
    void incrementAvailable(Long id);

    List<ParkingLotEntity> findByOwnerId(Long ownerId);

    Page<ParkingLotEntity> findByOwnerId(Long ownerId, Pageable pageable);

    List<ParkingLotEntity> findAllByIdIn(List<Long> ids);

    Page<ParkingLotEntity> findByOwnerIdAndStatus(Long ownerId, ParkingLotStatus status, Pageable pageable);

    @Query(value = "SELECT count(*) FROM parking_lot WHERE status = 'ACTIVE'", nativeQuery = true)
    Long getTotalActiveParkingLot();

    @Query(value = """
            SELECT p.*
            FROM parking_lot p
            WHERE p.status = 'ACTIVE'
            """,
            nativeQuery = true)
    List<ParkingLotEntity> getAllActiveParkingLots();
}
