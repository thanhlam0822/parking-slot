package com.example.parking_lot_service.rest;

import com.example.parking_lot_service.dto.request.parking_lot_verification.VerifyParkingLotRequestDto;
import com.example.parking_lot_service.dto.response.ApiResponse;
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

    @PreAuthorize("hasRole('ADMIN')")
    @PostMapping("/verify-parking-lot")
    public ResponseEntity<ApiResponse<Void>> verifyParkingLot(@RequestBody VerifyParkingLotRequestDto requestDto,
                                                              @AuthenticationPrincipal CustomUserDetails currentUser) {
        service.approve(requestDto, currentUser.getUserId());
        return ResponseEntity.ok(ApiResponse.ok("Phê duyệt bãi đỗ thành công!"));
    }

    @PreAuthorize("hasRole('ADMIN')")
    @PostMapping("/reject-parking-lot")
    public ResponseEntity<ApiResponse<Void>> rejectParkingLot(@RequestBody VerifyParkingLotRequestDto requestDto,
                                 @AuthenticationPrincipal CustomUserDetails currentUser) {
        service.reject(requestDto, currentUser.getUserId());
        return ResponseEntity.ok(ApiResponse.ok("Đã từ chối xác minh bãi đỗ!"));
    }

    @PreAuthorize("hasRole('ADMIN')")
    @GetMapping("/get-stats")
    public ResponseEntity<ParkingLotVerificationStatsResponse> getStats() {
        return ResponseEntity.ok(service.getStats());
    }
}
