package com.example.user_service.dto.response;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class CheckoutSuccessDto {
    private String licensePlate;
    private BigDecimal finalFee;
    private LocalDateTime now;
    private Long userId;
}
