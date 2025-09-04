package com.example.parking_lot_service.entity;

import jakarta.persistence.*;
import lombok.*;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Entity
@Table(name = "`order`")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class OrderEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String licensePlate;

    private LocalDateTime startTime;

    private LocalDateTime endTime;

    private Long deviceIdIn;

    private Long deviceIdOut;

    private Long parkingLotId;

    private BigDecimal fee;

    private Long bookingId;
}

