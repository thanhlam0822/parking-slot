package com.example.parking_lot_service.repository;

import com.example.parking_lot_service.entity.ParkingLotPathEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface ParkingLotPathRepository extends JpaRepository<ParkingLotPathEntity,Long> {
}
