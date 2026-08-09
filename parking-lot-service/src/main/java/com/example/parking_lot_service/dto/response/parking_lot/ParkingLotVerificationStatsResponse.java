package com.example.parking_lot_service.dto.response.parking_lot;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class ParkingLotVerificationStatsResponse {
    private Long waitingRequest;
    private Long newRequestToday;
    private Long verifiedRequestToday;
    private Long rejectedRequestToday;
}
