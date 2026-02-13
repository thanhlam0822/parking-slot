package com.example.parking_lot_service.entity;


import com.example.parking_lot_service.enums.RevenueType;
import jakarta.persistence.*;
import lombok.*;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.UUID;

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
