package com.example.parking_lot_service.rest;

import com.example.parking_lot_service.service.ParkingLotVerificationService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequiredArgsConstructor
@RequestMapping("/parking-lot-verification")
public class ParkingLotVerificationController {
    private final ParkingLotVerificationService service;

    @PostMapping("/verify-parking-lot")
    public void verifyParkingLot(@RequestParam Long parkingLotId,
                                 @RequestParam Long verificationId) {
        service.verifyParkingLot(parkingLotId, verificationId);
    }
}
