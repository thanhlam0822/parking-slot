package com.example.parking_lot_service.repository;

import com.example.parking_lot_service.dto.response.parking_lot.ParkingLotVerificationStatsResponse;
import com.example.parking_lot_service.entity.ParkingLotVerificationEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.Date;
import java.util.List;
import java.util.Optional;

@Repository
public interface ParkingLotVerificationRepository extends JpaRepository<ParkingLotVerificationEntity, Long> {
    List<ParkingLotVerificationEntity> findByParkingLotIdIn(List<Long> ids);

    @Query("""
            SELECT new com.example.parking_lot_service.dto.response.parking_lot.ParkingLotVerificationStatsResponse(
                SUM(CASE WHEN plv.status = 'PENDING' THEN 1L ELSE 0L END),
                SUM(CASE WHEN p.createdAt >= :startOfDay THEN 1L ELSE 0L END),
                SUM(CASE WHEN plv.status = 'APPROVED' AND plv.verifiedAt >= :startOfDay THEN 1L ELSE 0L END),
                SUM(CASE WHEN plv.status = 'REJECTED' AND plv.verifiedAt >= :startOfDay THEN 1L ELSE 0L END)
            )
            FROM ParkingLotVerificationEntity plv join ParkingLotEntity p on plv.parkingLotId = p.id
            """)
    ParkingLotVerificationStatsResponse getVerificationStats(@Param("startOfDay") Date startOfDay);

    Optional<ParkingLotVerificationEntity> findByParkingLotId(Long parkingLotId);
}
