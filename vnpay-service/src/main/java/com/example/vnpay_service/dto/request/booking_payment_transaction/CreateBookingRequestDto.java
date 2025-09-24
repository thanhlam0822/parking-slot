package com.example.vnpay_service.dto.request.booking_payment_transaction;

import lombok.Builder;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
@Builder
public class CreateBookingRequestDto {
    private Long parkingLotId;
    private LocalDateTime timeStartOrder;
    private Integer duration;
    private BigDecimal price;
    private Long userId;
    private String licensePlate;
}
