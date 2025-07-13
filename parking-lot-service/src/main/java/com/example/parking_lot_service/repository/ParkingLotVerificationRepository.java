package com.example.parking_lot_service.repository;

import com.example.parking_lot_service.entity.ParkingLotVerificationEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface ParkingLotVerificationRepository extends JpaRepository<ParkingLotVerificationEntity, Long> {
    List<ParkingLotVerificationEntity> findByParkingLotIdIn(List<Long> ids);
}
