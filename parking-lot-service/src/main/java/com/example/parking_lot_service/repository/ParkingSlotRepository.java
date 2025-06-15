package com.example.parking_lot_service.repository;

import com.example.parking_lot_service.entity.ParkingSlotEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface ParkingSlotRepository extends JpaRepository<ParkingSlotEntity, Long> {
    List<ParkingSlotEntity> findByParkingLotId(Long parkingLotId);
}
