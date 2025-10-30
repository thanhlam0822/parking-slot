package com.example.parking_lot_service.service;

import com.example.parking_lot_service.entity.ParkingLotGraphEntity;
import com.example.parking_lot_service.repository.ParkingLotGraphRepository;
import jakarta.persistence.EntityNotFoundException;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.Optional;

@Service
@RequiredArgsConstructor
public class ParkingLotGraphService {
    private final ParkingLotGraphRepository repository;

    public void saveGraph(ParkingLotGraphEntity entity) {
        Optional<ParkingLotGraphEntity> optional = repository.findByParkingLotId(entity.getParkingLotId());
        optional.ifPresent(graphEntity -> entity.setId(graphEntity.getId()));
        repository.save(entity);
    }

    public ParkingLotGraphEntity findByParkingLotId(Long parkingLotId) {
        return repository.findByParkingLotId(parkingLotId).orElseThrow(() ->
                new EntityNotFoundException("Not found graph")
        );
    }
}
