package com.example.parking_lot_service.dto.response.order;

import java.math.BigDecimal;
import java.time.LocalDateTime;

public final class OrderResponse {

    private OrderResponse() {
    }

    public record UserCheckOutResponse(
            String licensePlate,
            BigDecimal finalFee,
            LocalDateTime endTime
    ) {
    }
}
