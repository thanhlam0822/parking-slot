package com.example.parking_lot_service.rest;

import com.example.parking_lot_service.dto.request.parking_lot.CreateParkingLotRequestDto;
import com.example.parking_lot_service.dto.request.parking_lot.GetParkingLotsRequestDto;
import com.example.parking_lot_service.dto.response.parking_lot.ParkingLotDetailDto;
import com.example.parking_lot_service.dto.response.parking_lot.UnverifiedParkingLotDto;
import com.example.parking_lot_service.entity.ParkingLotEntity;
import com.example.parking_lot_service.security.CustomUserDetails;
import com.example.parking_lot_service.service.ParkingLotService;
import lombok.RequiredArgsConstructor;
import org.apache.kafka.common.errors.ResourceNotFoundException;
import org.springframework.data.domain.Page;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.util.List;

@RestController
@RequestMapping("/parking-lot")
@RequiredArgsConstructor
public class ParkingLotController {
    private final ParkingLotService parkingLotService;

    @PostMapping("/create")
    public ParkingLotEntity create(@RequestBody CreateParkingLotRequestDto requestDto,
                                   @AuthenticationPrincipal CustomUserDetails currentUser) {
        return parkingLotService.create(requestDto, currentUser.getUserId());
    }

    @GetMapping("get-unverified-parking-lots")
    public Page<UnverifiedParkingLotDto> getUnverifiedParkingLots(@RequestParam int page,
                                                                  @RequestParam int size) {
        return parkingLotService.getUnverifiedParkingLots(page, size);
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

    @GetMapping("/me/parking-lot")
    public ResponseEntity<ParkingLotEntity> getMyParkingLot(@AuthenticationPrincipal CustomUserDetails currentUser) {
        Long ownerId = currentUser.getUserId();
        ParkingLotEntity parkingLot = parkingLotService.getMyParkingLot(ownerId)
                .orElseThrow(() -> new ResourceNotFoundException("Không tìm thấy bãi xe của owner: " + ownerId));

        return ResponseEntity.ok(parkingLot);
    }
}
