package com.example.parking_lot_service.service;

import com.example.parking_lot_service.entity.ParkingLotEntity;
import com.example.parking_lot_service.entity.ParkingSlotEntity;
import com.example.parking_lot_service.enums.ParkingSlotStatus;
import com.example.parking_lot_service.repository.ParkingSlotRepository;
import jakarta.ws.rs.NotFoundException;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Lazy;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;

@Service
@RequiredArgsConstructor
public class ParkingSlotService {
    private static final String DEFAULT_SLOT_PREFIX = "SLOT_";
    private static final String NOT_FOUND_SLOT = "Slot not found";
    private ParkingSlotRepository repository;
    private ParkingLotService parkingLotService;

    @Autowired
    public ParkingSlotService(@Lazy ParkingSlotRepository repository,
                              @Lazy ParkingLotService parkingLotService) {
        this.repository = repository;
        this.parkingLotService = parkingLotService;
    }

    public void saveParkingSlotWhenCreateParkingSlot(int totalSlots, long parkingLotId) {
        List<ParkingSlotEntity> entities = new ArrayList<>();
        for (int i = 1; i <= totalSlots; i++) {
            ParkingSlotEntity slot = ParkingSlotEntity
                    .builder()
                    .parkingLotId(parkingLotId)
                    .slotCode(DEFAULT_SLOT_PREFIX + i)
                    .status(ParkingSlotStatus.FREE)
                    .build();
            entities.add(slot);
        }
        if (entities.isEmpty()) return;
        repository.saveAll(entities);
    }

    public List<ParkingSlotEntity> getSlots(Long parkingLotId) {
        return repository.findByParkingLotId(parkingLotId);
    }

    public void updateSlotStatus(Long id, ParkingSlotStatus status) {
        ParkingSlotEntity slot = repository.findById(id).orElseThrow(
                () -> new NotFoundException(NOT_FOUND_SLOT)
        );
        slot.setStatus(status);
        repository.save(slot);
    }

    public void addParkingSlot(Long parkingSlotId, int newSlots) {
        ParkingLotEntity parkingLotEntity = parkingLotService.findById(parkingSlotId);
        int oldTotalSlots = parkingLotEntity.getTotalSlots();
        int newTotalSlots = oldTotalSlots + newSlots;
        parkingLotEntity.setTotalSlots(newTotalSlots);
        parkingLotService.updateParkingLot(parkingLotEntity);
    }

    public void addSlot(int oldTotalSlots, int newTotalSlots, Long parkingLotId) {
        List<ParkingSlotEntity> entities = new ArrayList<>();
        for (int i = oldTotalSlots; i < newTotalSlots; i++) {
            ParkingSlotEntity slot = ParkingSlotEntity
                    .builder()
                    .parkingLotId(parkingLotId)
                    .slotCode(DEFAULT_SLOT_PREFIX + (i + 1))
                    .status(ParkingSlotStatus.FREE)
                    .build();
            entities.add(slot);
        }
        if (entities.isEmpty()) return;
        repository.saveAll(entities);
    }
}
