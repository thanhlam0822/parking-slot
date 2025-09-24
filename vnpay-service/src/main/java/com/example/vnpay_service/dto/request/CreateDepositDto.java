package com.example.vnpay_service.dto.request;

import lombok.Getter;
import lombok.Setter;

import java.time.LocalDateTime;

@Getter
@Setter
public class CreateDepositDto {
    private long amount;
    private String language = "vn";
    private String bankCode;
    private Long parkingLotId;
    private LocalDateTime timeStartOrder;
    private Integer duration;
    private String licensePlate;
}
