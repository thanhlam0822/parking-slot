package com.example.parking_lot_service.repository;

import com.example.parking_lot_service.entity.ParkingLotImageEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface ParkingLotImageRepository extends JpaRepository<ParkingLotImageEntity, Long> {
}
