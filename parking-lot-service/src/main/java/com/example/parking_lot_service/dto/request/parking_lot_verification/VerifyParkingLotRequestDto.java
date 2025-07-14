package com.example.parking_lot_service.dto.request.parking_lot_verification;

import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
public class VerifyParkingLotRequestDto {
    private Long parkingLotId;
    private Long verificationId;
    private String note;
}
