package com.example.parking_lot_service.dto.request.price_block;

import lombok.Getter;
import lombok.Setter;

import java.time.LocalDateTime;

@Getter
@Setter
public class GetPriceInfoRequestDto {
    private LocalDateTime bookingStart;
    private Integer duration;
    private Long parkingLotId;
}
