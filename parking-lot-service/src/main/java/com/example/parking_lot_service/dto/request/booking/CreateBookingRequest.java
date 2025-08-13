package com.example.parking_lot_service.dto.request.booking;

import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
public class CreateBookingRequest {
    private Long parkingLotId;
    private LocalDateTime timeStartOrder;
    private Integer duration;
    private BigDecimal price;
}
