package com.example.parking_lot_service.dto.request.parking_lot;

import com.example.parking_lot_service.enums.ParkingLotStatus;
import lombok.Getter;
import lombok.Setter;
import org.springframework.web.multipart.MultipartFile;

import java.math.BigDecimal;
import java.util.List;

@Getter
@Setter
public class CreateParkingLotRequestDto {
    private String name;
    private String address;
    private BigDecimal latitude;
    private BigDecimal longitude;
    private Integer totalSlots;
    private BigDecimal pricePerHour;
    private ParkingLotStatus status;
    private List<MultipartFile> images;
}
