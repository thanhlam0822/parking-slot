package com.example.parking_lot_service.dto.request;

import com.example.parking_lot_service.enums.PaymentType;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class CreatePaymentRequestDto {
    private long amount;
    private String bankCode;
    private Long userId;
    private PaymentType paymentType;
    private String ipAddress;
    private String language;
}