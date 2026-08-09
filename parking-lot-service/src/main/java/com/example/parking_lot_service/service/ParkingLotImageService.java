package com.example.parking_lot_service.service;

import com.example.parking_lot_service.entity.ParkingLotImageEntity;
import com.example.parking_lot_service.repository.ParkingLotImageRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
public class ParkingLotImageService {
    private final ParkingLotImageRepository repository;

    @Transactional
    public void save(ParkingLotImageEntity entity) {
        repository.save(entity);
    }

    List<ParkingLotImageEntity> findByParkingLotId(Long parkingLotId) {
        return repository.findByParkingLotId(parkingLotId);
    }
}
