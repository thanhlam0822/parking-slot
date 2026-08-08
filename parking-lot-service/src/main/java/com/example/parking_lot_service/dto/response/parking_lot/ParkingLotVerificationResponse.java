package com.example.parking_lot_service.dto.response.parking_lot;

import com.example.parking_lot_service.enums.VerificationStatus;
import lombok.*;

import java.util.Date;

@Getter
@Setter
@ToString
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ParkingLotVerificationResponse {
    private Long id;
    private Long parkingLotId;
    private String parkingLotName;
    private String parkingLotAddress;
    private String ownerName;
    private Date createdDate;
    private VerificationStatus status;
}
