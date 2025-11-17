package com.example.parking_lot_service.dto.request.parking_slot;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class SaveSlotRequestDto {
    private List<String> deletedSlots;
    private List<String> newSlots;
    private Long parkingLotId;
}
