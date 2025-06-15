package com.example.parking_lot_service.dto.request.parking_lot_verification;

import com.example.parking_lot_service.enums.VerificationStatus;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class SaveParkingLotVerificationRequestDto {

    private Long parkingLotId;

    private Long adminId;

    private VerificationStatus status;

    private String note;

}
