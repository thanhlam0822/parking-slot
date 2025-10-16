package com.example.parking_lot_service.dto.response.parking_lot;

import com.example.parking_lot_service.entity.PriceBlockEntity;
import lombok.*;

import java.math.BigDecimal;
import java.util.List;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class ParkingLotDetailDto {
    private Long id;
    private String name;
    private Double rate;
    private String address;
    private Integer available;
    private BigDecimal latitude;
    private BigDecimal longitude;
    private BigDecimal priceDefault;
    private Long reviewCount;
    private List<PriceBlockEntity> priceBlocks;
}
