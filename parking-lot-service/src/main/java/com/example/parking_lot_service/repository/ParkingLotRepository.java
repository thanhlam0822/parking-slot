package com.example.parking_lot_service.repository;

import com.example.parking_lot_service.entity.ParkingLotEntity;
import com.example.parking_lot_service.enums.ParkingLotStatus;
import com.example.parking_lot_service.enums.VerificationStatus;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.math.BigDecimal;
import java.util.List;

@Repository
public interface ParkingLotRepository extends JpaRepository<ParkingLotEntity, Long> {
    @Query(value = """
            SELECT p.*,
                   ST_Distance_Sphere(
                       POINT(p.longitude, p.latitude),
                       POINT(:longitude, :latitude)
                   ) AS distance
            FROM parking_lot p
            WHERE ST_Distance_Sphere(
                       POINT(p.longitude, p.latitude),
                       POINT(:longitude, :latitude)
                   ) <= :maxDistance
              AND s.status = 'ACTIVE'
            ORDER BY distance
            """,
            nativeQuery = true)
    List<ParkingLotEntity> getNearestParkingLots(BigDecimal latitude,
                                                BigDecimal longitude);

    @Query("""
            SELECT p from ParkingLotEntity p
            JOIN ParkingLotVerificationEntity plv ON p.id = plv.parkingLotId
            WHERE p.status = :parkingLotStatus
            AND plv.status = :verifiedStatus
            """)
    Page<ParkingLotEntity> getUnverifiedParkingLots(Pageable pageable,
                                                    ParkingLotStatus parkingLotStatus,
                                                    VerificationStatus verifiedStatus);
}
