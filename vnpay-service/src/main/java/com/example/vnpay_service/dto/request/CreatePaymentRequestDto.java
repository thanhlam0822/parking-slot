package com.example.vnpay_service.dto.request;

import com.example.vnpay_service.enums.PaymentType;
import lombok.Data;

@Data
public class CreatePaymentRequestDto {
    private long amount;
    private String bankCode;
    private Long userId;
    private PaymentType paymentType;
    private String ipAddress;
    private String language;
}
