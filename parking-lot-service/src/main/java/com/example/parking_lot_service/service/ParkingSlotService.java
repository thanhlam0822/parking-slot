package com.example.parking_lot_service.service;

import com.example.parking_lot_service.dto.request.parking_slot.SaveSlotRequestDto;
import com.example.parking_lot_service.entity.ParkingLotEntity;
import com.example.parking_lot_service.entity.ParkingLotPathEntity;
import com.example.parking_lot_service.entity.ParkingSlotEntity;
import com.example.parking_lot_service.enums.ParkingSlotStatus;
import com.example.parking_lot_service.repository.ParkingSlotRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Lazy;
import org.springframework.messaging.simp.SimpMessagingTemplate;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Slf4j
public class ParkingSlotService {
    private static final String DEFAULT_SLOT_PREFIX = "SLOT_";
    private static final String NOT_FOUND_SLOT = "Slot not found";
    private ParkingSlotRepository repository;
    private ParkingLotService parkingLotService;
    private ParkingLotPathService parkingLotPathService;
    private SimpMessagingTemplate messagingTemplate;

    @Autowired
    public ParkingSlotService(@Lazy ParkingSlotRepository repository,
                              @Lazy ParkingLotService parkingLotService,
                              @Lazy ParkingLotPathService parkingLotPathService,
                              @Lazy SimpMessagingTemplate messagingTemplate) {
        this.repository = repository;
        this.parkingLotService = parkingLotService;
        this.parkingLotPathService = parkingLotPathService;
        this.messagingTemplate = messagingTemplate;
    }

    public void saveParkingSlots(SaveSlotRequestDto dto) {
        Long parkingLotId = dto.getParkingLotId();

        saveNewSlots(dto.getNewSlots(), parkingLotId);
        deleteSlots(dto.getDeletedSlots());
    }

    private void saveNewSlots(List<String> newSlots, Long parkingLotId) {
        if (newSlots == null || newSlots.isEmpty()) return;

        List<ParkingSlotEntity> slotEntities = newSlots.stream()
                .map(slot -> ParkingSlotEntity.builder()
                        .slotCode(slot)
                        .parkingLotId(parkingLotId)
                        .level("1")
                        .status(ParkingSlotStatus.FREE)
                        .build())
                .toList();

        repository.saveAll(slotEntities);
    }

    private void deleteSlots(List<String> deletedSlots) {
        if (deletedSlots == null || deletedSlots.isEmpty()) return;

        List<ParkingSlotEntity> entities = repository.findBySlotCodeIn(deletedSlots);
        if (!entities.isEmpty()) {
            repository.deleteAll(entities);
        }
    }

    public List<ParkingSlotEntity> getSlots(Long parkingLotId) {
        return repository.findByParkingLotId(parkingLotId);
    }

    public void updateStatusByMac(String mac, ParkingSlotStatus status) {
        ParkingSlotEntity slot = repository.findByMacAddress(mac)
                .orElseThrow(() -> new RuntimeException(NOT_FOUND_SLOT));
        slot.setStatus(status);
        repository.save(slot);

        log.info("Receive from sensor with address {} and status {}", mac, status);
        messagingTemplate.convertAndSend("/topic/parking-update", "REFRESH_DATA");
        log.info("Đã bắn tín hiệu WebSocket cho Slot: {}", slot.getSlotCode());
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

    public String getNearestParkingSlot(Long parkingLotId, String startNode) {
        List<ParkingSlotEntity> slotEntities = repository.findByParkingLotId(parkingLotId);
        Map<String, ParkingSlotStatus> mapSlotStatus = slotEntities.stream()
                .collect(Collectors.toMap(ParkingSlotEntity::getSlotCode, ParkingSlotEntity::getStatus));
        return parkingLotPathService.getPathsByStartNode(startNode, parkingLotId)
                .stream()
                .map(ParkingLotPathEntity::getToNode)
                .filter(toNode -> mapSlotStatus.get(toNode) == ParkingSlotStatus.FREE)
                .findFirst()
                .orElse(null);
    }

    public ParkingSlotEntity getSlotByStatus(Long parkingLotId, ParkingSlotStatus status) {
        return repository.findFirstByParkingLotIdAndStatus(parkingLotId, status);
    }
}
