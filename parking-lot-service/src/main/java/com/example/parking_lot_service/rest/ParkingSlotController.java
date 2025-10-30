package com.example.parking_lot_service.rest;

import com.example.parking_lot_service.dto.request.parking_slot.SaveSlotRequestDto;
import com.example.parking_lot_service.service.ParkingSlotService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/parking-slot")
@RequiredArgsConstructor
public class ParkingSlotController {

    private final ParkingSlotService service;

    @PostMapping("/save-slots")
    public void saveSlots(@RequestBody List<SaveSlotRequestDto> slots) {
        service.saveParkingSlots(slots);
    }
}
