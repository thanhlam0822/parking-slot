package com.example.parking_lot_service.dto.response.parking_lot;

import com.example.parking_lot_service.enums.ParkingLotStatus;
import com.example.parking_lot_service.enums.VerificationStatus;
import lombok.*;

import java.math.BigDecimal;
import java.util.Date;
import java.util.List;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class ApprovalParkingLotDetail {
    private Long parkingLotId;
    private String parkingLotName;
    private String ownerName;
    private VerificationStatus verifyStatus;
    private ParkingLotStatus parkingLotStatus;
    private Integer capacity;
    private Integer availableSlots;
    private BigDecimal priceDefault;
    private String address;
    private Date createdAt;
    private Date updatedAt;
    private BigDecimal lat;
    private BigDecimal lng;
    private List<String> images;
}
