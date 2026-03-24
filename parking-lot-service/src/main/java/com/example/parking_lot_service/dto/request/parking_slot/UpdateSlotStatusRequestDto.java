package com.example.parking_lot_service.dto.request.parking_slot;

import com.example.parking_lot_service.enums.ParkingSlotStatus;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class UpdateSlotStatusRequestDto {
    private String macAddress;
    private ParkingSlotStatus status;
}
