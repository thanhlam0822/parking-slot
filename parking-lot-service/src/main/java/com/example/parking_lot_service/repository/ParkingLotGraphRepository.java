package com.example.parking_lot_service.repository;

import com.example.parking_lot_service.entity.ParkingLotGraphEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface ParkingLotGraphRepository extends JpaRepository<ParkingLotGraphEntity, Long> {
    Optional<ParkingLotGraphEntity> findByParkingLotId(Long parkingLotId);
}
