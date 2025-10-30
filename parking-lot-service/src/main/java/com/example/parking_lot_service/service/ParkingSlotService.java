package com.example.parking_lot_service.service;

import com.example.parking_lot_service.dto.request.parking_slot.SaveSlotRequestDto;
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

    public void saveParkingSlots(List<SaveSlotRequestDto> slots) {
        if (slots.isEmpty()) return;
        List<ParkingSlotEntity> slotEntities = new ArrayList<>();
        slots.forEach(slot -> {
            ParkingSlotEntity slotEntity = ParkingSlotEntity
                    .builder()
                    .slotCode(slot.getSlotCode())
                    .parkingLotId(slot.getParkingLotId())
                    .level("1")
                    .status(ParkingSlotStatus.FREE)
                    .build();
            slotEntities.add(slotEntity);
        });
        repository.saveAll(slotEntities);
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
        int oldTotalSlots = parkingLotEntity.getCapacity();
        int newTotalSlots = oldTotalSlots + newSlots;
        parkingLotEntity.setCapacity(newTotalSlots);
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
