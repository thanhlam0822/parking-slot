package com.example.parking_lot_service.dto.request.booking;

import lombok.Data;
import lombok.ToString;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
@ToString
public class CreateBookingRequest {
    private Long parkingLotId;
    private LocalDateTime timeStartOrder;
    private Integer duration;
    private BigDecimal price;
    private Long userId;
    private String licensePlate;
}
