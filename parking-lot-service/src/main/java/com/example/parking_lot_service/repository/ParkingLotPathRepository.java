package com.example.parking_lot_service.repository;

import com.example.parking_lot_service.entity.ParkingLotPathEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface ParkingLotPathRepository extends JpaRepository<ParkingLotPathEntity, Long> {
    @Query("""
            SELECT p FROM ParkingLotPathEntity p
            WHERE p.fromNode = :startNode
            AND p.parkingLotId = :parkingLotId
            ORDER BY p.distance ASC
            """)
    List<ParkingLotPathEntity> getPathsByStartNode(String startNode, Long parkingLotId);
}
