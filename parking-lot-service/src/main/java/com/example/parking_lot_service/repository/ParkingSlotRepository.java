package com.example.parking_lot_service.repository;

import com.example.parking_lot_service.entity.ParkingSlotEntity;
import com.example.parking_lot_service.enums.ParkingSlotStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface ParkingSlotRepository extends JpaRepository<ParkingSlotEntity, Long> {
    List<ParkingSlotEntity> findByParkingLotId(Long parkingLotId);

    List<ParkingSlotEntity> findBySlotCodeIn(List<String> slotCodes);

    ParkingSlotEntity findFirstByParkingLotIdAndStatus(Long parkingLotId, ParkingSlotStatus status);

    Optional<ParkingSlotEntity> findByMacAddress(String macAddress);
}
