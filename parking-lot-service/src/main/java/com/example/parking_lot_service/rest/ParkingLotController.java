package com.example.parking_lot_service.rest;

import com.example.parking_lot_service.dto.request.parking_lot.CreateParkingLotRequestDto;
import com.example.parking_lot_service.entity.ParkingLotEntity;
import com.example.parking_lot_service.security.CustomUserDetails;
import com.example.parking_lot_service.service.ParkingLotService;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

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
}
