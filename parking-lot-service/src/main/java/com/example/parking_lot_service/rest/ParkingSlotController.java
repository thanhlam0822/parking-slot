package com.example.parking_lot_service.rest;

import com.example.parking_lot_service.dto.request.parking_slot.SaveSlotRequestDto;
import com.example.parking_lot_service.dto.request.parking_slot.UpdateSlotStatusRequestDto;
import com.example.parking_lot_service.entity.ParkingSlotEntity;
import com.example.parking_lot_service.enums.ParkingSlotStatus;
import com.example.parking_lot_service.service.ParkingSlotService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/parking-slot")
@RequiredArgsConstructor
@Slf4j
public class ParkingSlotController {

    private final ParkingSlotService service;

    @PostMapping("/save-slots")
    public void saveSlots(@RequestBody SaveSlotRequestDto slot) {
        service.saveParkingSlots(slot);
    }

    @GetMapping("/get-nearest-slot")
    public ResponseEntity<String> getNearestParkingSlot(@RequestParam Long parkingLotId, @RequestParam String startNode) {
        return ResponseEntity.ok(service.getNearestParkingSlot(parkingLotId, startNode));
    }

    @GetMapping("/get-all-slots")
    public ResponseEntity<List<ParkingSlotEntity>> getSlots(@RequestParam Long parkingLotId) {
        return ResponseEntity.ok(service.getSlots(parkingLotId));
    }

    @GetMapping("/get-slot-by-status")
    public ResponseEntity<ParkingSlotEntity> getSlotByStatus(@RequestParam Long parkingLotId,
                                                             @RequestParam ParkingSlotStatus status) {
        return ResponseEntity.ok(service.getSlotByStatus(parkingLotId, status));
    }

    @PostMapping("/update-slot-status")
    public void updateSlotStatus(@RequestBody UpdateSlotStatusRequestDto requestDto) {
        String macAddress = requestDto.getMacAddress();
        ParkingSlotStatus status = requestDto.getStatus();
        log.info("Receive from sensor with address {} and status {}", macAddress, status);
        service.updateStatusByMac(requestDto.getMacAddress(), requestDto.getStatus());
    }
}
