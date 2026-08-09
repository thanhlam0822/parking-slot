package com.example.parking_lot_service.rest;

import com.example.parking_lot_service.dto.request.parking_lot_verification.VerifyParkingLotRequestDto;
import com.example.parking_lot_service.dto.response.parking_lot.ParkingLotVerificationStatsResponse;
import com.example.parking_lot_service.security.CustomUserDetails;
import com.example.parking_lot_service.service.ParkingLotVerificationService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

@RestController
@RequiredArgsConstructor
@RequestMapping("/parking-lot-verification")
public class ParkingLotVerificationController {
    private final ParkingLotVerificationService service;

    @PostMapping("/verify-parking-lot")
    public void verifyParkingLot(@RequestBody VerifyParkingLotRequestDto requestDto,
                                 @AuthenticationPrincipal CustomUserDetails currentUser) {
        service.verifyParkingLot(requestDto, currentUser.getUserId());
    }

    @PostMapping("/reject-parking-lot")
    public void rejectParkingLot(@RequestBody VerifyParkingLotRequestDto requestDto,
                                 @AuthenticationPrincipal CustomUserDetails currentUser) {
        service.rejectParkingLot(requestDto.getVerificationId(), requestDto.getNote(), currentUser.getUserId());
    }

    @PreAuthorize("hasRole('ADMIN')")
    @GetMapping("/get-stats")
    public ResponseEntity<ParkingLotVerificationStatsResponse> getStats() {
        return ResponseEntity.ok(service.getStats());
    }
}
