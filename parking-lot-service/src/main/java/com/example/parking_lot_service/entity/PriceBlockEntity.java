package com.example.parking_lot_service.entity;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalTime;

@Entity
@Table(name = "price_block")
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class PriceBlockEntity {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    private LocalTime startTime;
    private LocalTime endTime;
    private BigDecimal priceUnit;
    private Long parkingLotId;
}
