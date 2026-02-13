package com.example.parking_lot_service.dto.response.parking_lot_revenue;

import java.math.BigDecimal;
import java.time.DayOfWeek;
import java.time.LocalDate;

public class ParkingLotRevenueResponseDto {

    public record DailyRevenueResponse(
            LocalDate date,
            DayOfWeek dayOfWeek,
            BigDecimal amount
    ) {
    }

}
