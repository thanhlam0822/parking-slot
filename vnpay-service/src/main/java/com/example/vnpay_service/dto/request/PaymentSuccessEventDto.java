package com.example.vnpay_service.dto.request;

import lombok.AllArgsConstructor;
import lombok.Data;

import java.math.BigDecimal;

@Data
@AllArgsConstructor
public class PaymentSuccessEventDto {
    private String txnRef;
    private Long userId;
    private BigDecimal amount;
}
