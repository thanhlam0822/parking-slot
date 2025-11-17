package com.example.parking_lot_service.service;

import com.example.parking_lot_service.dto.request.parking_lot_path.SaveParkingLotPathRequestDto;
import com.example.parking_lot_service.entity.ParkingLotPathEntity;
import com.example.parking_lot_service.repository.ParkingLotPathRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;

@Service
@RequiredArgsConstructor
public class ParkingLotPathService {
    private final ParkingLotPathRepository repository;

    public void savePaths(List<SaveParkingLotPathRequestDto> paths) {
        if (paths.isEmpty()) return;
        List<ParkingLotPathEntity> entities = new ArrayList<>();
        paths.forEach(path -> {
            ParkingLotPathEntity entity = ParkingLotPathEntity
                    .builder()
                    .parkingLotId(path.getParkingLotId())
                    .fromNode(path.getFrom())
                    .toNode(path.getTo())
                    .distance(path.getDistance())
                    .build();
            entities.add(entity);
        });
        repository.saveAll(entities);
    }

    List<ParkingLotPathEntity> getPathsByStartNode(String startNode, Long parkingLotId) {
        return repository.getPathsByStartNode(startNode, parkingLotId);
    }
}
