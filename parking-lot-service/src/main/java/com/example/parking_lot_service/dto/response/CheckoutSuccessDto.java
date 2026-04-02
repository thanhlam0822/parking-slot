package com.example.parking_lot_service.dto.response;

import lombok.AllArgsConstructor;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
@AllArgsConstructor
public class CheckoutSuccessDto {
    private String licensePlate;
    private BigDecimal finalFee;
    private LocalDateTime now;
    private Long userId;
}
