package com.example.parking_lot_service.entity;


import com.example.parking_lot_service.enums.RevenueType;
import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Entity
@Table(name = "parking_lot_revenue")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class ParkingLotRevenueEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column
    private Long parkingLotId;

    @Column
    private String txnRef;

    @Enumerated(EnumType.STRING)
    private RevenueType revenueType;

    @Column
    private BigDecimal amount;

    @Column
    private LocalDateTime occurredAt;

    @Column
    private LocalDateTime createdAt;
}
