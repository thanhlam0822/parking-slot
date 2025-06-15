package com.example.parking_lot_service.dto.request.parking_lot;

import lombok.Getter;
import lombok.Setter;

import java.math.BigDecimal;

@Getter
@Setter
public class GetParkingLotsRequestDto {
    private int page;
    private int size;
    private String keyword;
    private BigDecimal latitude;
    private BigDecimal longitude;
}
