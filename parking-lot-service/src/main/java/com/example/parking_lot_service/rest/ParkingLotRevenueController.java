package com.example.parking_lot_service.rest;

import com.example.parking_lot_service.dto.response.ApiResponse;
import com.example.parking_lot_service.dto.response.parking_lot.RevenueByMonthProjection;
import com.example.parking_lot_service.dto.response.parking_lot_revenue.ParkingLotRevenueResponseDto;
import com.example.parking_lot_service.security.CustomUserDetails;
import com.example.parking_lot_service.service.ParkingLotRevenueService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/parking-lot-revenue")
@RequiredArgsConstructor
public class ParkingLotRevenueController {

    private final ParkingLotRevenueService service;

    @GetMapping("/get-weekly-revenue-for-owner")
    public ResponseEntity<List<ParkingLotRevenueResponseDto.DailyRevenueResponse>> getWeeklyRevenueForOwner(@AuthenticationPrincipal CustomUserDetails currentUser) {
        return ResponseEntity.ok(service.getWeeklyRevenueForOwner(currentUser.getUserId()));
    }

    @GetMapping("/get-revenue-by-month")
    public ResponseEntity<ApiResponse<List<RevenueByMonthProjection>>> getRevenueByMonth() {
        List<RevenueByMonthProjection> revenue = service.getRevenueByMonth();
        return ResponseEntity.ok(ApiResponse.ok(revenue));
    }
}
