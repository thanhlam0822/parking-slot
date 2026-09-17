package com.example.parking_lot_service.rest;

import com.example.parking_lot_service.dto.request.parking_lot.CreateParkingLotRequestDto;
import com.example.parking_lot_service.dto.request.parking_lot.GetParkingLotsRequestDto;
import com.example.parking_lot_service.dto.response.ApiResponse;
import com.example.parking_lot_service.dto.response.parking_lot.ApprovalParkingLotDetail;
import com.example.parking_lot_service.dto.response.parking_lot.ParkingLotDetailDto;
import com.example.parking_lot_service.dto.response.parking_lot.ParkingLotDto;
import com.example.parking_lot_service.dto.response.parking_lot.ParkingLotVerificationResponse;
import com.example.parking_lot_service.entity.ParkingLotEntity;
import com.example.parking_lot_service.enums.VerificationStatus;
import com.example.parking_lot_service.security.CustomUserDetails;
import com.example.parking_lot_service.service.ParkingLotService;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.util.List;

@RestController
@RequestMapping("/parking-lot")
@RequiredArgsConstructor
public class ParkingLotController {
    private final ParkingLotService parkingLotService;

    @PostMapping(value = "/create", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public ParkingLotEntity create(@ModelAttribute CreateParkingLotRequestDto requestDto,
                                   @AuthenticationPrincipal CustomUserDetails currentUser) {
        return parkingLotService.create(requestDto, currentUser.getUserId());
    }

    @PreAuthorize("hasRole('ADMIN')")
    @GetMapping("get-parking-lots-by-verification-status")
    public Page<ParkingLotVerificationResponse> getParkingLotsByVerificationStatus(@RequestParam int page,
                                                                                   @RequestParam int size,
                                                                                   @RequestParam(name = "status", required = false) VerificationStatus status,
                                                                                   @RequestParam(name = "keyword", required = false) String keyword) {
        return parkingLotService.getParkingLotsByVerificationStatus(page, size, status, keyword);
    }

    @PreAuthorize("hasRole('ADMIN')")
    @GetMapping("get-approval-parking-lot-detail")
    public ResponseEntity<ApprovalParkingLotDetail> getApprovalParkingLotDetail(@RequestParam Long parkingLotId) {
        return ResponseEntity.ok(parkingLotService.getApprovalParkingLotDetail(parkingLotId));
    }

    @GetMapping("/get-nearest-parking-lots")
    public List<ParkingLotEntity> getParkingLots(@RequestParam BigDecimal latitude,
                                                 @RequestParam BigDecimal longitude) {
        return parkingLotService.getParkingLots(
                latitude,
                longitude
        );
    }

    @PostMapping("/filter-parking-lots")
    public List<ParkingLotEntity> filterParkingLots(@RequestBody GetParkingLotsRequestDto requestDto) {
        return parkingLotService.filterParkingLots(requestDto);
    }

    @GetMapping("/get-parking-lot-detail")
    public ResponseEntity<ParkingLotDetailDto> getParkingLotDetail(@RequestParam Long parkingLotId) {
        return ResponseEntity.ok(parkingLotService.getParkingLotDetail(parkingLotId));
    }

    @GetMapping("/parking-lot-stats")
    public ResponseEntity<ParkingLotDto.ParkingLotStat> getParkingLotStats(@AuthenticationPrincipal CustomUserDetails currentUser) {
        return ResponseEntity.ok(parkingLotService.getParkingLotStats(currentUser.getUserId()));
    }

    @GetMapping("/get-owner-parking-lots")
    public ResponseEntity<Page<ParkingLotEntity>> getOwnerParkingLots(@AuthenticationPrincipal CustomUserDetails currentUser,
                                                                      @RequestParam int page,
                                                                      @RequestParam int size) {
        return ResponseEntity.ok(parkingLotService.getOwnerParkingLots(currentUser.getUserId(), page, size));
    }

    @GetMapping("/my-active-parking-lots")
    public ResponseEntity<Page<ParkingLotEntity>> getMyActiveParkingLots(@AuthenticationPrincipal CustomUserDetails currentUser,
                                                                         @RequestParam int page,
                                                                         @RequestParam int size) {
        Page<ParkingLotEntity> result = parkingLotService.getMyActiveParkingLots(currentUser.getUserId(), page, size);
        return ResponseEntity.ok(result);
    }

    @PreAuthorize("hasRole('ADMIN')")
    @GetMapping("/system-admin-stat")
    public ResponseEntity<ApiResponse<ParkingLotDto.SystemAdminStat>> getSystemAdminStat() {
        ParkingLotDto.SystemAdminStat stats = parkingLotService.getSystemAdminStat();
        return ResponseEntity.ok(ApiResponse.ok(stats));
    }

    @GetMapping("/get-all-active-parking-lots")
    public ResponseEntity<ApiResponse<List<ParkingLotEntity>>> getAllActiveParkingLots() {
        List<ParkingLotEntity> parkingLotEntities = parkingLotService.getAllActiveParkingLots();
        return ResponseEntity.ok(ApiResponse.ok(parkingLotEntities));
    }
}
