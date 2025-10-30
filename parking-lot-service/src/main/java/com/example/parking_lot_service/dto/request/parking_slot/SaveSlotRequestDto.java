package com.example.parking_lot_service.dto.request.parking_slot;

import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
public class SaveSlotRequestDto {
    private Long parkingLotId;

    private String slotCode;
}
