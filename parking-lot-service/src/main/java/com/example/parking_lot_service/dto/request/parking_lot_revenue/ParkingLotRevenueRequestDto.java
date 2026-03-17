package com.example.parking_lot_service.dto.request.parking_lot_revenue;

import com.example.parking_lot_service.enums.RevenueType;
import lombok.Builder;

import java.math.BigDecimal;
import java.time.LocalDateTime;

public class ParkingLotRevenueRequestDto {
    @Builder
    public record SaveRevenueRequestDto(
            Long parkingLotId, String txnRef, RevenueType revenueType, BigDecimal amount, LocalDateTime occurredAt
    ) {
    }
}
