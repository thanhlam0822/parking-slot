package com.example.parking_lot_service.repository;

import com.example.parking_lot_service.entity.PriceBlockEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface PriceBlockRepository extends JpaRepository<PriceBlockEntity, Long> {
    List<PriceBlockEntity> findByParkingLotId(Long parkingLotId);
}
