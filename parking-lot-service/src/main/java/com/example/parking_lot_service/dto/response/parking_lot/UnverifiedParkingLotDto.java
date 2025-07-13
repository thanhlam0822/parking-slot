package com.example.parking_lot_service.dto.response.parking_lot;

import com.example.parking_lot_service.dto.response.user.UserDto;
import com.example.parking_lot_service.entity.ParkingLotEntity;
import com.example.parking_lot_service.entity.ParkingLotVerificationEntity;
import lombok.Builder;
import lombok.Getter;
import lombok.Setter;
import lombok.ToString;

@Getter
@Setter
@ToString
@Builder
public class UnverifiedParkingLotDto {
    private Long id;
    private String gmail;
    private ParkingLotEntity parkingLot;
    private ParkingLotVerificationEntity parkingLotVerification;
    private UserDto userDto;
}
