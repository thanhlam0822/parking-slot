package com.example.parking_lot_service.dto.response.parking_lot;

import lombok.Builder;

import java.math.BigDecimal;

public class ParkingLotDto {

    @Builder
    public record ParkingLotStat(Integer totalParkingLots, Integer totalParkingSlots, Integer totalFreeSlots,
                                 BigDecimal totalRevenue,
                                 Long totalTraffic) {
    }

    @Builder
    public record SystemAdminStat(Long totalActiveParkingLot,
                                  BigDecimal totalRevenue,
                                  Long totalTransaction) {
    }
}
