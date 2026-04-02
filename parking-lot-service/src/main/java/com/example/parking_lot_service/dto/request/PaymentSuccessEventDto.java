package com.example.parking_lot_service.dto.request;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class PaymentSuccessEventDto {
    private String txnRef;
    private Long userId;
    private BigDecimal amount;
    private LocalDateTime paymentTime;
    private Long authId;
}

