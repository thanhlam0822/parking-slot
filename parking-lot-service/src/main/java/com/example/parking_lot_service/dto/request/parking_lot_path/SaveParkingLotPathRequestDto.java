package com.example.parking_lot_service.dto.request.parking_lot_path;

import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
public class SaveParkingLotPathRequestDto {
    private Long parkingLotId;
    private String from;
    private String to;
    private Double distance;
}
