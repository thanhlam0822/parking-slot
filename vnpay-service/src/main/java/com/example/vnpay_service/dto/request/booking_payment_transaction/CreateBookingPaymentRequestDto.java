package com.example.vnpay_service.dto.request.booking_payment_transaction;

import lombok.*;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class CreateBookingPaymentRequestDto {
    private Long parkingLotId;
    private LocalDateTime timeStartOrder;
    private Integer duration;
    private BigDecimal price;
    private String txnRef;
    private String licensePlate;
}
