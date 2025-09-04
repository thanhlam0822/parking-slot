package com.example.parking_lot_service.dto.request.order;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class SaveOrderRequestDto {
    private String licensePlate;

    private Long deviceIdIn;

    private Long deviceIdOut;

    private Long parkingLotId;

    private Long bookingId;
}
